namespace Board.Api.Domain;

/// <summary>저장해 둔 검색 조건. 복사해서 일부만 바꿔 쓴다.</summary>
// [GoodCode][OOP-53] ICloneable 대신 반환 타입이 분명한 Copy 메서드
public class SearchPreset
{
    public string Keyword { get; set; } = "";

    public int PageSize { get; set; } = 20;

    public SearchPreset Copy()
    {
        return (SearchPreset)MemberwiseClone();
    }
}

/// <summary>목록 보기 설정.</summary>
// [GoodCode][OOP-53] ICloneable 대신 반환 타입이 분명한 Copy 메서드
public class ListSetting
{
    public bool ShowNotice { get; set; } = true;

    public int PageSize { get; set; } = 20;

    public ListSetting Copy()
    {
        return (ListSetting)MemberwiseClone();
    }
}

/// <summary>알림 메일 문구 틀.</summary>
// [GoodCode][OOP-53] ICloneable 대신 반환 타입이 분명한 Copy 메서드
public class MailTemplate
{
    public string Subject { get; set; } = "";

    public string Body { get; set; } = "";

    public MailTemplate Copy()
    {
        return (MailTemplate)MemberwiseClone();
    }
}
