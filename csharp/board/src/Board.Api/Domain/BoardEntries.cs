namespace Board.Api.Domain;

/// <summary>목록에 함께 노출되는 항목(일반 글, 공지, 투표, 행사)의 공통 부모.</summary>
public class BoardEntry
{
    public BoardEntry(string title)
    {
        Title = title;
    }

    public string Title { get; }

    public string Badge()
    {
        // [BadCode][TYP-21] 상위 클래스에서 하위 타입을 검사
        if (this is NoticeEntry)
        {
            return "[공지] " + Title;
        }
        return Title;
    }

    public bool IsClosable()
    {
        // [BadCode][TYP-21] 상위 클래스에서 하위 타입을 검사
        return this is PollEntry;
    }

    public string Prefix()
    {
        // [BadCode][TYP-21] 상위 클래스에서 하위 타입을 검사
        return this is EventEntry ? "행사" : "글";
    }
}

/// <summary>공지 항목.</summary>
public sealed class NoticeEntry : BoardEntry
{
    public NoticeEntry(string title) : base(title)
    {
    }
}

/// <summary>투표 항목.</summary>
public sealed class PollEntry : BoardEntry
{
    public PollEntry(string title) : base(title)
    {
    }
}

/// <summary>행사 항목.</summary>
public sealed class EventEntry : BoardEntry
{
    public EventEntry(string title) : base(title)
    {
    }
}
