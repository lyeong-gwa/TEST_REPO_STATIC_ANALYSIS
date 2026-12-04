using Board.Api.Domain;
using Board.Api.Support;

namespace Board.Api.Web.Dtos;

public sealed record PostCreateRequest(string? CategoryCode, string? Title, string? Content, string? Tags, bool Notice);

public sealed record PostUpdateRequest(string? Title, string? Content, string? Tags);

public sealed record PostResponse(
    long Id,
    long CategoryId,
    long AuthorId,
    string Title,
    string Content,
    int ViewCount,
    int LikeCount,
    bool Notice,
    IReadOnlyList<string> Tags,
    DateTime CreatedAt,
    DateTime UpdatedAt)
{
    public static PostResponse From(Post post)
    {
        return new PostResponse(
            post.Id,
            post.CategoryId,
            post.AuthorId,
            post.Title,
            post.Content,
            post.ViewCount,
            post.LikeCount,
            post.Notice,
            TextUtils.SplitTags(post.Tags),
            post.CreatedAt,
            post.UpdatedAt);
    }
}

public sealed record PostSummaryResponse(long Id, string Title, int ViewCount, int LikeCount, bool Notice, DateTime CreatedAt)
{
    public static PostSummaryResponse From(Post post)
    {
        return new PostSummaryResponse(post.Id, post.Title, post.ViewCount, post.LikeCount, post.Notice, post.CreatedAt);
    }
}

public sealed record PageResponse<T>(IReadOnlyList<T> Items, int Page, int Size, long Total, int TotalPages);

public sealed record CommentRequest(string? Content, long? ParentId);

public sealed record CommentResponse(long Id, long PostId, long AuthorId, long? ParentId, string Content, bool Deleted, DateTime CreatedAt)
{
    public static CommentResponse From(Comment comment)
    {
        return new CommentResponse(
            comment.Id,
            comment.PostId,
            comment.AuthorId,
            comment.ParentId,
            comment.Content,
            comment.Deleted,
            comment.CreatedAt);
    }
}
