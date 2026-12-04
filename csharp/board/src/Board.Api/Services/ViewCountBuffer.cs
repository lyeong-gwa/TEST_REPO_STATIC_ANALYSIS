using Board.Api.Config;
using Board.Api.Repositories;
using Microsoft.Extensions.Options;

namespace Board.Api.Services;

/// <summary>조회수를 메모리에 모았다가 한 번에 DB 에 반영한다.</summary>
public sealed class ViewCountBuffer
{
    private readonly object _sync = new object();
    private readonly PostRepository _posts;
    private Dictionary<long, int> _pending = new Dictionary<long, int>();
    private int _flushing;

    public ViewCountBuffer(PostRepository posts)
    {
        _posts = posts;
    }

    public void Increment(long postId)
    {
        lock (_sync)
        {
            _pending.TryGetValue(postId, out int current);
            _pending[postId] = current + 1;
        }
    }

    public int Pending(long postId)
    {
        lock (_sync)
        {
            return _pending.TryGetValue(postId, out int count) ? count : 0;
        }
    }

    /// <summary>모인 조회수를 DB 에 반영하고 반영한 게시글 수를 돌려준다.</summary>
    public int Flush()
    {
        // [GoodCode][BLK-08] 대기하는 동안 Thread.Yield 로 CPU 를 양보
        while (Interlocked.CompareExchange(ref _flushing, 1, 0) != 0)
        {
            Thread.Yield();
        }
        try
        {
            Dictionary<long, int> snapshot;
            lock (_sync)
            {
                snapshot = _pending;
                _pending = new Dictionary<long, int>();
            }
            foreach (KeyValuePair<long, int> pair in snapshot)
            {
                _posts.AddViews(pair.Key, pair.Value);
            }
            return snapshot.Count;
        }
        finally
        {
            Volatile.Write(ref _flushing, 0);
        }
    }
}

/// <summary>조회수 버퍼를 주기적으로 DB 에 반영하는 백그라운드 서비스.</summary>
public sealed class ViewCountFlushWorker : BackgroundService
{
    private readonly ViewCountBuffer _buffer;
    private readonly TimeSpan _interval;
    private readonly ILogger<ViewCountFlushWorker> _logger;

    public ViewCountFlushWorker(ViewCountBuffer buffer, IOptions<BoardOptions> options, ILogger<ViewCountFlushWorker> logger)
    {
        _buffer = buffer;
        _interval = TimeSpan.FromSeconds(Math.Max(1, options.Value.ViewFlushIntervalSeconds));
        _logger = logger;
    }

    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        // [GoodCode][CTL-19] 취소 요청 여부를 반복 조건으로 사용
        while (!stoppingToken.IsCancellationRequested)
        {
            await Task.Delay(_interval, stoppingToken);
            int flushed = _buffer.Flush();
            _logger.LogDebug("조회수 반영: 게시글 {Count}건", flushed);
        }
    }
}
