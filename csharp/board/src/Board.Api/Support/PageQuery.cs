namespace Board.Api.Support;

/// <summary>페이지 번호(1부터)와 크기.</summary>
public readonly record struct PageQuery(int Page, int Size)
{
    public const int DefaultSize = 20;
    public const int MaxSize = 100;

    public int Offset => (Page - 1) * Size;

    /// <summary>쿼리스트링 값을 해석한다. 숫자가 아니거나 범위를 벗어나면 기본값을 쓴다.</summary>
    public static PageQuery Parse(string? page, string? size)
    {
        int parsedPage = int.TryParse(page, out int p) && p > 0 ? p : 1;
        int parsedSize = int.TryParse(size, out int s) && s > 0 ? Math.Min(s, MaxSize) : DefaultSize;
        return new PageQuery(parsedPage, parsedSize);
    }

    public int TotalPages(long total)
    {
        return total == 0 ? 1 : (int)((total + Size - 1) / Size);
    }
}
