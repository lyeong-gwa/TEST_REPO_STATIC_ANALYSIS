namespace Board.Api.Domain;

/// <summary>게시글을 식별하는 키.</summary>
public sealed class PostKey : IEquatable<PostKey>
{
    public PostKey(long postId)
    {
        PostId = postId;
    }

    public long PostId { get; }

    public bool Equals(PostKey? other)
    {
        return other != null && PostId == other.PostId;
    }

    public override bool Equals(object? obj)
    {
        // [GoodCode][OOP-55] PostKey 로 변환하여 Equals(PostKey) 호출
        return Equals(obj as PostKey);
    }

    public override int GetHashCode()
    {
        return PostId.GetHashCode();
    }
}

/// <summary>댓글을 식별하는 키.</summary>
public sealed class CommentKey : IEquatable<CommentKey>
{
    public CommentKey(long postId, long commentId)
    {
        PostId = postId;
        CommentId = commentId;
    }

    public long PostId { get; }

    public long CommentId { get; }

    public bool Equals(CommentKey? other)
    {
        return other != null && PostId == other.PostId && CommentId == other.CommentId;
    }

    public override bool Equals(object? obj)
    {