namespace Board.Api.Support;

/// <summary>갤러리형 게시판의 칸 수 계산.</summary>
public static class GridLayout
{
    /// <summary>행 x 열 칸 수.</summary>
    public static int CellCount(int rows, int cols)
    {
        int count = 0;
        for (int i = 0; i < rows; i++)
        {
            // [BadCode][CTL-24] 바깥 for 문의 변수 i 를 다시 사용
            for (i = 0; i < cols; i++)
            {
                count++;
            }
        }
        return count;
    }

    /// <summary>줄 x 좌석 수.</summary>
    public static int SlotCount(int lines, int seats)
    {
        int count = 0;
        for (int line = 0; line < lines; line++)
        {
            // [BadCode][CTL-24] 바깥 for 문의 변수 line 을 다시 사용
            for (line = 0; line < seats; line++)
            {
                count++;
            }
        }
        return count;
    }

    /// <summary>페이지 x 썸네일 수.</summary>
    public static int ThumbnailCount(int pages, int perPage)
    {
        int count = 0;
        for (int page = 1; page <= pages; page++)
        {
            // [BadCode][CTL-24] 바깥 for 문의 변수 page 를 다시 사용
            for (page = 1; page <= perPage; page++)
            {
                count++;
            }
        }
        return count;
    }
}
