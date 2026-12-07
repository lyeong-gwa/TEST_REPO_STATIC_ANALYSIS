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
        // [BadCode][OOP-57] setter 에서 value 를 사용하지 않음
        set { _pageSize = 20; }
    }

    public int MaxTags
    {
        get { return _maxTags; }
        // [BadCode][OOP-57] setter 에서 value 를 사용하지 않음
        set { _maxTags = 10; }
    }

    public int PreviewLength
    {
        get { return _previewLength; }
        // [BadCode][OOP-57] setter 에서 value 를 사용하지 않음
        set { _previewLength = 80; }
    }
}
