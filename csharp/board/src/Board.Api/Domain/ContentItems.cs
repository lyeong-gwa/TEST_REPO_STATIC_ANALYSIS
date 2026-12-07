namespace Board.Api.Domain;

/// <summary>목록에 나오는 항목의 공통 부분.</summary>
public class ContentItem
{
    public string Title { get; init; } = "";

    public virtual int Level { get; init; }

    public virtual string Place { get; init; } = "";

    public virtual int Votes { get; init; }

    public string NoticeLabel()
    {
        // [GoodCode][TYP-21] 가상 속성으로 하위 클래스 값을 읽음
        return Level + ":" + Title;
    }

    public string EventLabel()
    {
        // [GoodCode][TYP-21] 가상 속성으로 하위 클래스 값을 읽음
        return Place + ":" + Title;
    }

    public string PollLabel()
    {
        // [GoodCode][TYP-21] 가상 속성으로 하위 클래스 값을 읽음
        return Votes + ":" + Title;
    }
}

public sealed class NoticeItem : ContentItem
{
    public override int Level { get; init; }
}

public sealed class EventItem : ContentItem
{
    public override string Place { get; init; } = "";
}

public sealed class PollItem : ContentItem
{
    public override int Votes { get; init; }
}
