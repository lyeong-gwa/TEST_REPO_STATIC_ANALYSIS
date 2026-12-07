using Board.Api.Repositories;
using Board.Api.Support;

namespace Board.Api.Services;

/// <summary>
/// 관리자가 실행하는 태그 재색인 작업. 모든 게시글의 태그를 다시 정규화해 저장한다.
/// 오래 걸릴 수 있어 별도 스레드에서 돈다.
/// </summary>
public sealed class ReindexJob
{
    private readonly PostRepository _posts;
    private readonly ILogger<ReindexJob> _logger;
    private readonly object _sync = new object();
    private Thread? _thread;
    private CancellationTokenSource? _cancellation;
    private int _processed;

    public ReindexJob(PostRepository posts, ILogger<ReindexJob> logger)
    {
        _posts = posts;
        _logger = logger;
    }

    public int Processed => Volatile.Read(ref _processed);

    public bool Running
    {
        get
        {
            lock (_sync)
            {
                return _thread != null && _thread.IsAlive;
            }
        }
    }

    public bool Start()
    {
        lock (_sync)
        {
            if (_thread != null && _thread.IsAlive)
            {
                return false;
            }
            Interlocked.Exchange(ref _processed, 0);
            var cancellation = new CancellationTokenSource();
            _cancellation?.Dispose();
            _cancellation = cancellation;
            _thread = new Thread(() => Run(cancellation.Token)) { IsBackground = true, Name = "tag-reindex" };
            _thread.Start();
            return true;
        }
    }

    public void Cancel()
    {
        lock (_sync)
        {
            if (_thread != null && _thread.IsAlive)
            {
                // [GoodCode][CON-09][API-25] 취소 토큰으로 협조적 종료를 요청
                _cancellation?.Cancel();
                _logger.LogWarning("태그 재색인 취소 요청");
            }
        }
    }

    private void Run(CancellationToken token)
    {
        List<KeyValuePair<long, string?>> items = _posts.FindAllTags();
        foreach (KeyValuePair<long, string?> item in items)
        {
            if (!token.IsCancellationRequested)
            {
                Reindex(item.Key, item.Value);
            }
        }
        _logger.LogInformation("태그 재색인 완료: {Count}건", Processed);
    }

    private void Reindex(long postId, string? tags)
    {
        string normalized = string.Join(",", TextUtils.SplitTags(tags));
        if (!string.Equals(normalized, tags ?? "", StringComparison.Ordinal))
        {
            _posts.UpdateTags(postId, normalized);
        }
        Interlocked.Increment(ref _processed);
    }
}
