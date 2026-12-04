using Board.Api.Data;
using Board.Api.Domain;
using Microsoft.Data.Sqlite;

namespace Board.Api.Repositories;

/// <summary>posts / post_likes 테이블.</summary>
public sealed class PostRepository
{
    private const string Columns =
        "id, category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at";

    private readonly DbExecutor _db;

    public PostRepository(DbExecutor db)
    {
        _db = db;
    }

    public Post? FindById(long id)
    {
        return _db.QuerySingle(
            "SELECT " + Columns + " FROM posts WHERE id = $id",
            p => p.AddWithValue("$id", id),
            Map);
    }

    public List<Post> FindPublished(long? categoryId, int offset, int limit)
    {
        return _db.Query(
            "SELECT " + Columns + " FROM posts WHERE status = 'P' AND ($category IS NULL OR category_id = $category) "
            + "ORDER BY notice DESC, id DESC LIMIT $limit OFFSET $offset",
            p =>
            {
                p.AddWithValue("$category", DbValues.OrNull(categoryId));
                p.AddWithValue("$limit", limit);
                p.AddWithValue("$offset", offset);
            },
            Map);
    }

    public long CountPublished(long? categoryId)
    {
        return _db.Scalar(
            "SELECT COUNT(*) FROM posts WHERE status = 'P' AND ($category IS NULL OR category_id = $category)",
            p => p.AddWithValue("$category", DbValues.OrNull(categoryId)));
    }

    public List<Post> Search(string keyword, int limit)
    {
        return _db.Query(
            "SELECT " + Columns + " FROM posts WHERE status = 'P' AND (title LIKE $kw OR content LIKE $kw OR tags LIKE $kw) "
            + "ORDER BY id DESC LIMIT $limit",
            p =>
            {
                p.AddWithValue("$kw", "%" + keyword + "%");
                p.AddWithValue("$limit", limit);
            },
            Map);
    }

    public long Insert(Post post)
    {
        return _db.Insert(
            "INSERT INTO posts (category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at) "
            + "VALUES ($category, $author, $title, $content, $status, 0, 0, $notice, $tags, $created, $updated)",
            p =>
            {
                p.AddWithValue("$category", post.CategoryId);
                p.AddWithValue("$author", post.AuthorId);
                p.AddWithValue("$title", post.Title);
                p.AddWithValue("$content", post.Content);
                p.AddWithValue("$status", PostStatusCodes.ToCode(post.Status));
                p.AddWithValue("$notice", post.Notice);
                p.AddWithValue("$tags", DbValues.OrNull(post.Tags));
                p.AddWithValue("$created", DbValues.ToDb(post.CreatedAt));
                p.AddWithValue("$updated", DbValues.ToDb(post.UpdatedAt));
            });
    }

    public void Update(Post post)
    {
        _db.Execute(
            "UPDATE posts SET title = $title, content = $content, tags = $tags, updated_at = $updated WHERE id = $id",
            p =>
            {
                p.AddWithValue("$title", post.Title);
                p.AddWithValue("$content", post.Content);
                p.AddWithValue("$tags", DbValues.OrNull(post.Tags));
                p.AddWithValue("$updated", DbValues.ToDb(post.UpdatedAt));
                p.AddWithValue("$id", post.Id);
            });
    }

    public void UpdateStatus(long id, PostStatus status, DateTime now)
    {
        _db.Execute(
            "UPDATE posts SET status = $status, updated_at = $now WHERE id = $id",
            p =>
            {
                p.AddWithValue("$status", PostStatusCodes.ToCode(status));
                p.AddWithValue("$now", DbValues.ToDb(now));
                p.AddWithValue("$id", id);
            });
    }

    public void UpdateTags(long id, string tags)
    {
        _db.Execute(
            "UPDATE posts SET tags = $tags WHERE id = $id",
            p =>
            {
                p.AddWithValue("$tags", tags);
                p.AddWithValue("$id", id);
            });
    }

    public void AddViews(long id, int delta)
    {
        _db.Execute(
            "UPDATE posts SET view_count = view_count + $delta WHERE id = $id",
            p =>
            {
                p.AddWithValue("$delta", delta);
                p.AddWithValue("$id", id);
            });
    }

    /// <summary>좋아요를 추가한다. 이미 누른 회원이면 false.</summary>
    public bool AddLike(long postId, long memberId)
    {
        int inserted = _db.Execute(
            "INSERT OR IGNORE INTO post_likes (post_id, member_id) VALUES ($post, $member)",
            p =>
            {
                p.AddWithValue("$post", postId);
                p.AddWithValue("$member", memberId);
            });
        if (inserted > 0)
        {
            _db.Execute(
                "UPDATE posts SET like_count = like_count + 1 WHERE id = $post",
                p => p.AddWithValue("$post", postId));
        }
        return inserted > 0;
    }

    public List<KeyValuePair<long, string?>> FindAllTags()
    {
        return _db.Query(
            "SELECT id, tags FROM posts WHERE status <> 'D' ORDER BY id",
            null,
            r => new KeyValuePair<long, string?>(r.Long("id"), r.NullableStr("tags")));
    }

    private static Post Map(SqliteDataReader reader)
    {
        return new Post
        {
            Id = reader.Long("id"),
            CategoryId = reader.Long("category_id"),
            AuthorId = reader.Long("author_id"),
            Title = reader.Str("title"),
            Content = reader.Str("content"),
            Status = PostStatusCodes.FromCode(reader.Str("status")),
            ViewCount = reader.Int("view_count"),
            LikeCount = reader.Int("like_count"),
            Notice = reader.Bool("notice"),
            Tags = reader.NullableStr("tags"),
            CreatedAt = reader.Date("created_at"),
            UpdatedAt = reader.Date("updated_at"),
        };
    }
}
