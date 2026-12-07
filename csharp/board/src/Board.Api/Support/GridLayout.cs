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
            // [GoodCode][CTL-24] 안쪽 반복문에 별도 변수 j 사용
            for (int j = 0; j < cols; j++)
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
            // [GoodCode][CTL-24] 안쪽 반복문에 별도 변수 seat 사용
            for (int seat = 0; seat < seats; seat++)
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
            // [GoodCode][CTL-24] 안쪽 반복문에 별도 변수 item 사용
            for (int item = 1; item <= perPage; item++)
            {
                count++;
            }
        }
        return count;
    }
}
