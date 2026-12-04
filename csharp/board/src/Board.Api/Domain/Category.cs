namespace Board.Api.Domain;

/// <summary>게시판 카테고리 (공지, 자유, 질문 ...).</summary>
public class Category
{
    public long Id { get; set; }

    public string Code { get; set; } = "";

    public string Name { get; set; } = "";

    public int SortOrder { get; set; }

    /// <summary>false 이면 관리자만 글을 쓸 수 있다.</summary>
    public bool Writable { get; set; } = true;
}
