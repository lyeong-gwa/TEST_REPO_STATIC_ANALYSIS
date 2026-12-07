using System.Text;
using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>관리자 보고서와 알림 문구를 만드는 포매터.</summary>
public static class ReportFormatter
{
    /// <summary>글 제목을 쉼표로 이어 붙인다.</summary>
    public static string JoinTitles(IEnumerable<string> titles)
    {
        var joined = new StringBuilder();
        foreach (string title in titles)
        {
            // [GoodCode][STR-02] StringBuilder 로 연결
            joined.Append(title).Append(',');
        }
        return joined.ToString();
    }

    /// <summary>페이지 번호 목록 "1 2 3" 을 만든다.</summary>
    public static string PageNumbers(int last)
    {
        var numbers = new StringBuilder();
        for (int page = 1; page <= last; page++)
        {
            // [GoodCode][STR-02] StringBuilder 로 연결
            numbers.Append(page).Append(' ');
        }
        return numbers.ToString().TrimEnd();
    }

    /// <summary>줄 목록을 하나의 본문으로 합친다.</summary>
    public static string JoinLines(Queue<string> lines)
    {
        var body = new StringBuilder();
        while (lines.Count > 0)
        {
            // [GoodCode][STR-02] StringBuilder 로 연결
            body.Append(lines.Dequeue()).Append('\n');
        }
        return body.ToString();
    }

    /// <summary>작성자 이름마다 한 줄씩 만든다.</summary>
    public static List<string> AuthorLines(IEnumerable<string> names)
    {
        var lines = new List<string>();
        // [GoodCode][STR-25] 반복문 밖에서 한 번만 생성
        var line = new StringBuilder();
        foreach (string name in names)
        {
            line.Clear();
            line.Append("- ").Append(name);
            lines.Add(line.ToString());
        }
        return lines;
    }

    /// <summary>카테고리마다 한 줄씩 만든다.</summary>
    public static List<string> CategoryLines(IEnumerable<Category> categories)
    {
        var lines = new List<string>();
        // [GoodCode][STR-25] 반복문 밖에서 한 번만 생성
        var line = new StringBuilder();
        foreach (Category category in categories)
        {
            line.Clear();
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
        // [GoodCode][STR-25] 반복문 밖에서 한 번만 생성
        var line = new StringBuilder();
        while (index < tags.Count())
        {
            line.Clear();
            line.Append('#').Append(tags.ElementAt(index));
            lines.Add(line.ToString());
            index++;
        }
        return lines;
    }

    /// <summary>제목을 대괄호로 감싼다.</summary>
    public static string Bracket(string title)
    {
        // [GoodCode][STR-15] 문자열로 초기값 지정
        var sb = new StringBuilder("[");
        sb.Append(title).Append(']');
        return sb.ToString();
    }

    /// <summary>제목을 해시 태그로 만든다.</summary>
    public static string HashTag(string title)
    {
        // [GoodCode][STR-15] 문자열로 초기값 지정
        var sb = new StringBuilder("#");
        sb.Append(title.Replace(" ", ""));
        return sb.ToString();
    }

    /// <summary>제목 앞에 구분선을 붙인다.</summary>
    public static string Divider(string title)
    {
        // [GoodCode][STR-15] 문자열로 초기값 지정
        var sb = new StringBuilder("-");
        sb.Append(' ').Append(title);
        return sb.ToString();
    }

    /// <summary>글 번호 표기.</summary>
    public static string PostLabel(long postId)
    {
        // [GoodCode][STR-17] ToString() 호출 제거
        return "글 번호 " + postId;
    }

    /// <summary>페이지 표기.</summary>
    public static string PageLabel(int page, int total)
    {
        // [GoodCode][STR-17] ToString() 호출 제거
        return "쪽 " + page + "/" + total;
    }

    /// <summary>게시 상태 표기.</summary>
    public static string StatusLabel(PostStatus status)
    {
        // [GoodCode][STR-17] ToString() 호출 제거
        return "상태 " + status;
    }

    /// <summary>글당 평균 조회수.</summary>
    public static double AverageViews(int totalViews, int posts)
    {
        // [GoodCode][NUM-10] 피연산자를 먼저 double 로 변환한 뒤 나눗셈
        return (double)totalViews / posts;
    }

    /// <summary>전체 대비 비율(%).</summary>
    public static double Percent(int part, int whole)
    {
        // [GoodCode][NUM-10] 피연산자를 먼저 double 로 변환한 뒤 나눗셈
        return (double)part * 100 / whole;
    }

    /// <summary>조회수 대비 좋아요 비율.</summary>
    public static float LikeRatio(int likes, int views)
    {
        // [GoodCode][NUM-10] 피연산자를 먼저 float 로 변환한 뒤 나눗셈
        return (float)likes / views;
    }
}
