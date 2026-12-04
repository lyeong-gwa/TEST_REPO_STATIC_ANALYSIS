namespace Board.Api.Domain;

/// <summary>게시글 첨부파일 메타데이터. 실제 파일은 StorageRoot 아래 StoredName 으로 저장된다.</summary>
public class Attachment
{
    public long Id { get; set; }

    public long PostId { get; set; }

    public string OriginalName { get; set; } = "";

    public string StoredName { get; set; } = "";

    public long SizeBytes { get; set; }

    public string ContentType { get; set; } = "application/octet-stream";

    public DateTime CreatedAt { get; set; }
}
