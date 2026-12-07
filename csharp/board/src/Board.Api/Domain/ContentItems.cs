namespace Board.Api.Domain;

/// <summary>목록에 나오는 항목의 공통 부분.</summary>
public class ContentItem
{
    public string Title { get; init; } = "";

    public string NoticeLabel()
    {
        // [BadCode][TYP-21] this 를 하위 클래스 NoticeItem 으로 캐스팅
        NoticeItem notice = (NoticeItem)this;
        return notice.Level + ":" + Title;
    }

    public string EventLabel()
    {
        // [BadCode][TYP-21] this 를 하위 클래스 EventItem 으로 캐스팅
        EventItem item = (EventItem)this;
        return item.Place + ":" + Title;
    }

    public string PollLabel()
    {
        // [BadCode][TYP-21] this 를 하위 클래스 PollItem 으로 캐스팅
        PollItem item = (PollItem)this;
        return item.Votes + ":" + Title;
    }
}

public sealed class NoticeItem : ContentItem
{
    public int Level { get; init; }
}

public sealed class EventItem : ContentItem
{
    public string Place { get; init; } = "";
}

public sealed class PollItem : ContentItem
{
    public int Votes { get; init; }
}
