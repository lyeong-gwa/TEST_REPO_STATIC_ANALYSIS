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
            // [GoodCode][OOP-24] 출력할 제목을 직접 지정
            builder.Append(i + 1).Append(". ").Append("인기글 " + items[i].Title).Append('\n');
        }
        _trace.Add("compose:" + items.Count);
        return builder.ToString();
    }

    public string LogLine(DigestItem item)
    {
        // [GoodCode][OOP-24] 발송 대상의 제목과 작성자를 출력
        return "발송 대상 " + item.Title + "/" + item.Author;
    }

    public string Headline(DigestItem top)
    {
        _trace.Add("headline");
        // [GoodCode][OOP-24] 오늘의 1위 제목을 출력
        return "오늘의 1위 " + top.Title + " (" + top.Likes + ")";
    }

    public string TraceText()
    {
        return string.Join(",", _trace);
    }
}
