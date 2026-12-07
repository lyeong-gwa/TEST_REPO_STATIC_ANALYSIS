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
        // [GoodCode][CON-17] 전용 private 객체로 잠금
        lock (_sync)
        {
            _downloads++;
        }
    }
}

/// <summary>알림 문구, 메일 주소, 중복 방지 키를 모았다가 비우는 대기열.</summary>
public sealed class PendingNotices
{
    private readonly object _sync = new object();
    private List<string> _messages = new List<string>();
    private List<string> _recipients = new List<string>();
    private HashSet<string> _seen = new HashSet<string>();

    public void Add(string recipient, string message)
    {
        _messages.Add(message);
        _recipients.Add(recipient);
        _seen.Add(recipient + ":" + message);
    }

    public int Count => _messages.Count;

    public List<string> FlushMessages()
    {
        // [GoodCode][CON-19] 잠금 전용 readonly 객체 사용
        lock (_sync)
        {
            List<string> snapshot = _messages;
            _messages = new List<string>();
            return snapshot;
        }
    }

    public List<string> FlushRecipients()
    {
        // [GoodCode][CON-19] 잠금 전용 readonly 객체 사용
        lock (_sync)
        {
            List<string> snapshot = _recipients;
            _recipients = new List<string>();
            return snapshot;
        }
    }

    public int ForgetSeen()
    {
        // [GoodCode][CON-19] 잠금 전용 readonly 객체 사용
        lock (_sync)
        {
            int forgotten = _seen.Count;
            _seen = new HashSet<string>();
            return forgotten;
        }
    }
}

/// <summary>작업 큐가 신호를 기다리는 대기 지점.</summary>
public sealed class JobSignal
{
    private readonly object _queueLock = new object();

    public void WaitForJob(int millis)
    {
        lock (_queueLock)
        {
            // [GoodCode][CON-18] 잠근 객체에서 대기
            Monitor.Wait(_queueLock, millis);
        }
    }

    public void WaitForMail(int millis)
    {
        lock (_queueLock)
        {
            // [GoodCode][CON-18] 잠근 객체에서 대기
            Monitor.Wait(_queueLock, millis);
        }
    }

    public void WaitForExport(int millis)
    {
        lock (_queueLock)
        {
            // [GoodCode][CON-18] 잠근 객체에서 대기
            Monitor.Wait(_queueLock, millis);
        }
    }
}

/// <summary>사이트 전체 통계. 모든 인스턴스가 같은 static 카운터를 공유한다.</summary>
public sealed class SiteStatistics
{
    private static int _pageViews;
    private static int _logins;
    private static int _searches;

    public static int PageViews => Volatile.Read(ref _pageViews);

    public static int Logins => Volatile.Read(ref _logins);

    public static int Searches => Volatile.Read(ref _searches);

    public void RecordPageView()
    {
        // [GoodCode][OOP-56] static 메서드를 통해서만 공유 상태 변경
        IncreasePageViews();
    }

    public void RecordLogin()
    {
        // [GoodCode][OOP-56] static 메서드를 통해서만 공유 상태 변경
        IncreaseLogins();
    }

    public void RecordSearch()
    {
        // [GoodCode][OOP-56] static 메서드를 통해서만 공유 상태 변경
        IncreaseSearches();
    }

    private static void IncreasePageViews()
    {
        Interlocked.Increment(ref _pageViews);
    }

    private static void IncreaseLogins()
    {
        Interlocked.Increment(ref _logins);
    }

    private static void IncreaseSearches()
    {
        Interlocked.Increment(ref _searches);
    }
}

/// <summary>알림 메일 템플릿.</summary>
public sealed class NoticeMailTemplate
{
    // [GoodCode][OOP-54] readonly 로 불변성 명시
    private readonly string _subjectPrefix;
    // [GoodCode][OOP-54] readonly 로 불변성 명시
    private readonly string _footer;
    // [GoodCode][OOP-54] readonly 로 불변성 명시
    private readonly int _maxLines;

    public NoticeMailTemplate(string subjectPrefix, string footer, int maxLines)
    {
        _subjectPrefix = subjectPrefix;
        _footer = footer;
        _maxLines = maxLines;
    }

    public string Subject(string title)
    {
        return _subjectPrefix + " " + title;
    }

    public string Body(IEnumerable<string> lines)
    {
        return string.Join("\n", lines.Take(_maxLines)) + "\n" + _footer;
    }
}

/// <summary>목록 화면의 위치 커서.</summary>
public sealed class PageCursor
{
    private int offset;
    private int total;
    private readonly int limit;

    public PageCursor(int limit, int total)
    {
        this.limit = limit;
        this.total = total;
    }

    public int Offset => offset;

    public int Limit => limit;

    public int Total => total;

    private void MoveTo(int position)
    {
        offset = Math.Min(Math.Max(position, 0), total);
    }

    private void SetTotal(int value)
    {
        total = value;
        MoveTo(offset);
    }

    public void Advance(int size)
    {
        // [GoodCode][STY-05] 멤버와 겹치지 않는 지역 변수명 사용
        int nextOffset = Offset + size;
        MoveTo(nextOffset);
    }

    public void Rewind(int size)
    {
        // [GoodCode][STY-05] 멤버와 겹치지 않는 지역 변수명 사용
        int previousOffset = Offset - size;
        MoveTo(previousOffset);
    }

    public void Resize(int newTotal)
    {
        // [GoodCode][STY-05] 멤버와 겹치지 않는 지역 변수명 사용
        int bounded = Math.Max(newTotal, 0);
        SetTotal(bounded);
    }
}
