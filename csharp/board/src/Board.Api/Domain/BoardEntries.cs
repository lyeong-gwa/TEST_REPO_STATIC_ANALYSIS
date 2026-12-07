namespace Board.Api.Domain;

/// <summary>목록에 함께 노출되는 항목(일반 글, 공지, 투표, 행사)의 공통 부모.</summary>
public class BoardEntry
{
    public BoardEntry(string title)
    {
        Title = title;
    }

    public string Title { get; }

    // [GoodCode][TYP-21] 가상 메서드로 타입별 동작을 위임
    public virtual string Badge()
    {
        return Title;
    }

    // [GoodCode][TYP-21] 가상 메서드로 타입별 동작을 위임
    public virtual bool IsClosable()
    {
        return false;
    }

    // [GoodCode][TYP-21] 가상 메서드로 타입별 동작을 위임
    public virtual string Prefix()
    {
        return "글";
    }
}

/// <summary>공지 항목.</summary>
public sealed class NoticeEntry : BoardEntry
{
    public NoticeEntry(string title) : base(title)
    {
    }

    public override string Badge()
    {
        return "[공지] " + Title;
    }
}

/// <summary>투표 항목.</summary>
public sealed class PollEntry : BoardEntry
{
    public PollEntry(string title) : base(title)
    {
    }

    public override bool IsClosable()
    {
        return true;
    }
}

/// <summary>행사 항목.</summary>
public sealed class EventEntry : BoardEntry
{
    public EventEntry(string title) : base(title)
    {
    }

    public override string Prefix()
    {
        return "행사";
    }
}
