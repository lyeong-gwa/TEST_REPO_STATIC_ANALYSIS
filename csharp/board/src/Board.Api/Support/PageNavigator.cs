namespace Board.Api.Support;

/// <summary>목록 페이지 이동 범위 계산.</summary>
public static class PageNavigator
{
    /// <summary>요청 페이지를 1 이상 마지막 페이지 이하로 맞춘다.</summary>
    public static int Clamp(int page, int last)
    {
        int start = Math.Max(page, 1);
        // [BadCode][STY-06] 자기 자신에 대한 대입
        start = start;
        return Math.Min(start, Math.Max(last, 1));
    }

    /// <summary>한 페이지에서 건너뛸 글 수.</summary>
    public static int SkipCount(int page, int size)
    {
        int skip = (Math.Max(page, 1) - 1) * size;
        // [BadCode][STY-06] 자기 자신에 대한 대입
        skip = skip;
        return skip;
    }

    /// <summary>전체 글 수로 마지막 페이지를 구한다.</summary>
    public static int LastPage(int total, int size)
    {
        int last = (total + size - 1) / size;
        // [BadCode][STY-06] 자기 자신에 대한 대입
        last = last;
        return Math.Max(last, 1);
    }
}
