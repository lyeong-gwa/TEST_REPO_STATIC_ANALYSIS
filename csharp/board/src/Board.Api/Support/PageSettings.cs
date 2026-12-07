namespace Board.Api.Support;

/// <summary>목록 화면 설정 값. 세 값 모두 허용 범위의 기본 20/10/80 을 기준으로 한다.</summary>
public sealed class PageSettings
{
    private int _pageSize = 20;
    private int _maxTags = 10;
    private int _previewLength = 80;

    public int PageSize
    {
        get { return _pageSize; }
        // [GoodCode][OOP-57] 전달된 value 를 저장
        set { _pageSize = value; }
    }

    public int MaxTags
    {
        get { return _maxTags; }
        // [GoodCode][OOP-57] 전달된 value 를 저장
        set { _maxTags = value; }
    }

    public int PreviewLength
    {
        get { return _previewLength; }
        // [GoodCode][OOP-57] 전달된 value 를 저장
        set { _previewLength = value; }
    }
}
