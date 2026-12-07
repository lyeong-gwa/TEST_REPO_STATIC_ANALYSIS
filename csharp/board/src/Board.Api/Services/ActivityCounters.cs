namespace Board.Api.Services;

/// <summary>화면 활동(조회/좋아요/다운로드) 누적 카운터.</summary>
public sealed class ActivityCounters
{
    private readonly object _sync = new object();
    private int _views;
    private int _likes;
    private int _downloads;

    public int Views => Volatile.Read(ref _views);

    public int Likes => Volatile.Read(ref _likes);

    public int Downloads => Volatile.Read(ref _downloads);

    public void RecordView()
    {
        // [GoodCode][CON-17] 전용 private 객체로 잠금
        lock (_sync)
        {
            _views++;
        }
    }

    public void RecordLike()
    {
        // [GoodCode][CON-17] 전용 private 객체로 잠금
        lock (_sync)
        {
            _likes++;
        }
    }

    public void RecordDownload()
    {