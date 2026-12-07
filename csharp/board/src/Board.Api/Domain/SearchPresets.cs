namespace Board.Api.Domain;

/// <summary>저장해 둔 검색 조건. 복사해서 일부만 바꿔 쓴다.</summary>
// [BadCode][OOP-53] ICloneable 구현 - 얕은/깊은 복사가 불명확하고 object 를 반환
public class SearchPreset : ICloneable
{
    public string Keyword { get; set; } = "";

    public int PageSize { get; set; } = 20;

    public object Clone()
    {
        return MemberwiseClone();
    }
}

/// <summary>목록 보기 설정.</summary>
// [BadCode][OOP-53] ICloneable 구현 - 얕은/깊은 복사가 불명확하고 object 를 반환
public class ListSetting : ICloneable
{
    public bool ShowNotice { get; set; } = true;

    public int PageSize { get; set; } = 20;

    public object Clone()
    {
        return MemberwiseClone();
    }
}

/// <summary>알림 메일 문구 틀.</summary>
// [BadCode][OOP-53] ICloneable 구현 - 얕은/깊은 복사가 불명확하고 object 를 반환
public class MailTemplate : ICloneable
{
    public string Subject { get; set; } = "";

    public string Body { get; set; } = "";

    public object Clone()
    {
        return MemberwiseClone();
    }
}
