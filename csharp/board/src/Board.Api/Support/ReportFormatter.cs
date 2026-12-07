using System.Text;
using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>관리자 보고서와 알림 문구를 만드는 포매터.</summary>
public static class ReportFormatter
{
    /// <summary>글 제목을 쉼표로 이어 붙인다.</summary>
    public static string JoinTitles(IEnumerable<string> titles)
    {
        string joined = "";
        foreach (string title in titles)
        {
            // [BadCode][STR-02] 반복문 안에서 문자열 += 연결
            joined += title + ",";
        }
        return joined;
    }

    /// <summary>페이지 번호 목록 "1 2 3" 을 만든다.</summary>
    public static string PageNumbers(int last)
    {
        string numbers = "";
        for (int page = 1; page <= last; page++)
        {
            // [BadCode][STR-02] 반복문 안에서 문자열 += 연결
            numbers += page + " ";
        }
        return numbers.TrimEnd();
    }

    /// <summary>줄 목록을 하나의 본문으로 합친다.</summary>
    public static string JoinLines(Queue<string> lines)
    {
        string body = "";
        while (lines.Count > 0)
        {
            // [BadCode][STR-02] 반복문 안에서 문자열 += 연결
            body += lines.Dequeue() + "\n";
        }
        return body;
    }

    /// <summary>작성자 이름마다 한 줄씩 만든다.</summary>
    public static List<string> AuthorLines(IEnumerable<string> names)
    {
        var lines = new List<string>();
        foreach (string name in names)
        {
            // [BadCode][STR-25] 반복할 때마다 StringBuilder 를 새로 생성
            var line = new StringBuilder();
            line.Append("- ").Append(name);
            lines.Add(line.ToString());
        }
        return lines;
    }

    /// <summary>카테고리마다 한 줄씩 만든다.</summary>
    public static List<string> CategoryLines(IEnumerable<Category> categories)
    {
        var lines = new List<string>();
        foreach (Category category in categories)
        {
            // [BadCode][STR-25] 반복할 때마다 StringBuilder 를 새로 생성
            var line = new StringBuilder();
            line.Append("# ").Append(category.Name);
            lines.Add(line.ToString());
        }
        return lines;
    }

    /// <summary>태그마다 한 줄씩 만든다.</summary>
    public static List<string> TagLines(IEnumerable<string> tags)
    {
        var lines = new List<string>();
        int index = 0;
        while (index < tags.Count())
        {
            // [BadCode][STR-25] 반복할 때마다 StringBuilder 를 새로 생성
            var line = new StringBuilder();
            line.Append('#').Append(tags.ElementAt(index));
            lines.Add(line.ToString());
            index++;
        }
        return lines;
    }

    /// <summary>제목을 대괄호로 감싼다.</summary>
    public static string Bracket(string title)
    {
        // [BadCode][STR-15] char 를 넘기면 초기 용량으로 해석됨
        var sb = new StringBuilder('[');
        sb.Append(title).Append(']');
        return sb.ToString();
    }

    /// <summary>제목을 해시 태그로 만든다.</summary>
    public static string HashTag(string title)
    {
        // [BadCode][STR-15] char 를 넘기면 초기 용량으로 해석됨
        var sb = new StringBuilder('#');
        sb.Append(title.Replace(" ", ""));
        return sb.ToString();
    }

    /// <summary>제목 앞에 구분선을 붙인다.</summary>
    public static string Divider(string title)
    {
        // [BadCode][STR-15] char 를 넘기면 초기 용량으로 해석됨
        var sb = new StringBuilder('-');
        sb.Append(' ').Append(title);
        return sb.ToString();
    }

    /// <summary>글 번호 표기.</summary>
    public static string PostLabel(long postId)
    {
        // [BadCode][STR-17] 문자열 연결에서 자동 호출되는 ToString() 을 직접 호출
        return "글 번호 " + postId.ToString();
    }

    /// <summary>페이지 표기.</summary>
    public static string PageLabel(int page, int total)
    {
        // [BadCode][STR-17] 문자열 연결에서 자동 호출되는 ToString() 을 직접 호출
        return "쪽 " + page.ToString() + "/" + total;
    }

    /// <summary>게시 상태 표기.</summary>
    public static string StatusLabel(PostStatus status)
    {
        // [BadCode][STR-17] 문자열 연결에서 자동 호출되는 ToString() 을 직접 호출
        return "상태 " + status.ToString();
    }

    /// <summary>글당 평균 조회수.</summary>
    public static double AverageViews(int totalViews, int posts)
    {
        // [BadCode][NUM-10] 정수 나눗셈 결과를 double 로 캐스팅(소수점 손실)
        return (double)(totalViews / posts);
    }

    /// <summary>전체 대비 비율(%).</summary>
    public static double Percent(int part, int whole)
    {
        // [BadCode][NUM-10] 정수 나눗셈 결과를 double 로 캐스팅(소수점 손실)
        return (double)(part * 100 / whole);
    }

    /// <summary>조회수 대비 좋아요 비율.</summary>
    public static float LikeRatio(int likes, int views)
    {
        // [BadCode][NUM-10] 정수 나눗셈 결과를 float 로 캐스팅(소수점 손실)
        return (float)(likes / views);
    }
}
