using Board.Api.Data;
using Board.Api.Domain;
using Microsoft.Data.Sqlite;

namespace Board.Api.Repositories;

/// <summary>comments 테이블.</summary>
public sealed class CommentRepository
{
    private const string Columns = "id, post_id, author_id, parent_id, content, deleted, created_at";

    private readonly DbExecutor _db;

    public CommentRepository(DbExecutor db)
    {
        _db = db;
    }

    public List<Comment> FindByPost(long postId)
    {
        return _db.Query(
            "SELECT " + Columns + " FROM comments WHERE post_id = $post ORDER BY COALESCE(parent_id, id), id",
            p => p.AddWithValue("$post", postId),
            Map);
    }

    public Comment? FindById(long id)
    {
        return _db.QuerySingle(
            "SELECT " + Columns + " FROM comments WHERE id = $id",
            p => p.AddWithValue("$id", id),
            Map);
    }

    public long CountByPost(long postId)
    {
        return _db.Scalar(
            "SELECT COUNT(*) FROM comments WHERE post_id = $post AND deleted = 0",
            p => p.AddWithValue("$post", postId));
    }

    public long Insert(Comment comment)
    {
        return _db.Insert(
            "INSERT INTO comments (post_id, author_id, parent_id, content, deleted, created_at) "
            + "VALUES ($post, $author, $parent, $content, 0, $created)",
            p =>
            {
                p.AddWithValue("$post", comment.PostId);
                p.AddWithValue("$author", comment.AuthorId);
                p.AddWithValue("$parent", DbValues.OrNull(comment.ParentId));
                p.AddWithValue("$content", comment.Content);
                p.AddWithValue("$created", DbValues.ToDb(comment.CreatedAt));
            });
    }

    public void MarkDeleted(long id)
    {
        _db.Execute("UPDATE comments SET deleted = 1 WHERE id = $id", p => p.AddWithValue("$id", id));
    }

    private static Comment Map(SqliteDataReader reader)
    {
        return new Comment
        {
            Id = reader.Long("id"),
            PostId = reader.Long("post_id"),
            AuthorId = reader.Long("author_id"),
            ParentId = reader.NullableLong("parent_id"),
            Content = reader.Str("content"),
            Deleted = reader.Bool("deleted"),
            CreatedAt = reader.Date("created_at"),
        };
    }
}
