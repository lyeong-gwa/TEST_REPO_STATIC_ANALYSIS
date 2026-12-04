namespace Board.Api.Domain;

/// <summary>댓글. ParentId 가 있으면 대댓글이다.</summary>
public class Comment
{
    public long Id { get; set; }

    public long PostId { get; set; }

    public long AuthorId { get; set; }

    public long? ParentId { get; set; }

    public string Content { get; set; } = "";

    public bool Deleted { get; set; }

    public DateTime CreatedAt { get; set; }
}
