using System.Text;

namespace Board.Api.Services;

/// <summary>일간 다이제스트 메일에 들어가는 인기 게시글 한 건.</summary>
public sealed class DigestItem
{
    public string Title { get; init; } = "";

    public string Author { get; init; } = "";

    public int Likes { get; init; }
}

/// <summary>인기 게시글 목록을 다이제스트 본문과 발송 로그 줄로 바꾼다.</summary>
public sealed class DigestComposer
{
    private readonly List<string> _trace = new();

    public string Compose(IReadOnlyList<DigestItem> items)
    {
        var builder = new StringBuilder();
        for (int i = 0; i < items.Count; i++)
        {
            // [BadCode][OOP-24] ToString 을 재정의하지 않은 DigestItem 을 문자열에 이어 붙임 - 타입 이름만 출력됨
            builder.Append(i + 1).Append(". ").Append("인기글 " + items[i]).Append('\n');
        }
        _trace.Add("compose:" + items.Count);
        return builder.ToString();
    }

    public string LogLine(DigestItem item)
    {
        // [BadCode][OOP-24] 발송 대상 로그에 DigestItem 객체를 그대로 연결
        return "발송 대상 " + item;
    }

    public string Headline(DigestItem top)
    {
        _trace.Add("headline");
        // [BadCode][OOP-24] 오늘의 1위 문구에 DigestItem 객체를 그대로 연결
        return "오늘의 1위 " + top + " (" + top.Likes + ")";
    }

    public string TraceText()
    {
        return string.Join(",", _trace);
    }
}
