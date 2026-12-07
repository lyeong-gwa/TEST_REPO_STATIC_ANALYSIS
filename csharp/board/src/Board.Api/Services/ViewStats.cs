namespace Board.Api.Services;

/// <summary>게시판 활동 수치(조회, 추천, 공유)를 스레드 안전하게 센다.</summary>
public sealed class ViewStats
{
    private readonly object _sync = new();
    private int _views;
    private int _likes;
    private int _shares;

    public void Viewed()
    {
        // [GoodCode][CON-05] 증가 연산을 lock 안으로 이동
        lock (_sync)
        {
            _views++;
        }
    }

    public void Liked()
    {
        // [GoodCode][CON-05] 증가 연산을 lock 안으로 이동
        lock (_sync)
        {
            _likes++;
        }
    }

    public void Shared()
    {
        // [GoodCode][CON-05] 증가 연산을 lock 안으로 이동
        lock (_sync)
        {
            _shares++;
        }
    }

    public int Total()
    {
        lock (_sync)
        {
            return _views + _likes + _shares;
        }
    }
}
