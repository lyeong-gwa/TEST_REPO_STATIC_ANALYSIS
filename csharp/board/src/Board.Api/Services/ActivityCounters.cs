namespace Board.Api.Services;

/// <summary>화면 활동(조회/좋아요/다운로드) 누적 카운터.</summary>
public sealed class ActivityCounters
{
    private int _views;
    private int _likes;
    private int _downloads;

    public int Views => Volatile.Read(ref _views);

    public int Likes => Volatile.Read(ref _likes);

    public int Downloads => Volatile.Read(ref _downloads);

    public void RecordView()
    {
        // [BadCode][CON-17] this 를 잠금 대상으로 사용
        lock (this)
        {
            _views++;
        }
    }

    public void RecordLike()
    {
        // [BadCode][CON-17] this 를 잠금 대상으로 사용
        lock (this)
        {
            _likes++;
        }
    }

    public void RecordDownload()
    {
        // [BadCode][CON-17] this 를 잠금 대상으로 사용
        lock (this)
        {
            _downloads++;
        }
    }
}

/// <summary>알림 문구, 메일 주소, 중복 방지 키를 모았다가 비우는 대기열.</summary>
public sealed class PendingNotices
{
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
        // [BadCode][CON-19] 잠근 필드를 블록 안에서 다시 대입
        lock (_messages)
        {
            List<string> snapshot = _messages;
            _messages = new List<string>();
            return snapshot;
        }
    }

    public List<string> FlushRecipients()
    {
        // [BadCode][CON-19] 잠근 필드를 블록 안에서 다시 대입
        lock (_recipients)
        {
            List<string> snapshot = _recipients;
            _recipients = new List<string>();
            return snapshot;
        }
    }

    public int ForgetSeen()
    {
        // [BadCode][CON-19] 잠근 필드를 블록 안에서 다시 대입
        lock (_seen)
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
    private readonly object _signal = new object();

    public void WaitForJob(int millis)
    {
        lock (_queueLock)
        {
            // [BadCode][CON-18] 잠근 객체가 아닌 다른 객체에서 대기
            Monitor.Wait(_signal, millis);
        }
    }

    public void WaitForMail(int millis)
    {
        lock (_queueLock)
        {
            // [BadCode][CON-18] 잠근 객체가 아닌 다른 객체에서 대기
            Monitor.Wait(_signal, millis);
        }
    }

    public void WaitForExport(int millis)
    {
        lock (_queueLock)
        {
            // [BadCode][CON-18] 잠근 객체가 아닌 다른 객체에서 대기
            Monitor.Wait(_signal, millis);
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
        // [BadCode][OOP-56] 인스턴스 메서드에서 static 필드 수정
        _pageViews = _pageViews + 1;
    }

    public void RecordLogin()
    {
        // [BadCode][OOP-56] 인스턴스 메서드에서 static 필드 수정
        _logins = _logins + 1;
    }

    public void RecordSearch()
    {
        // [BadCode][OOP-56] 인스턴스 메서드에서 static 필드 수정
        _searches = _searches + 1;
    }
}

/// <summary>알림 메일 템플릿.</summary>
public sealed class NoticeMailTemplate
{
    // [BadCode][OOP-54] 생성자에서만 대입하는데 readonly 가 아님
    private string _subjectPrefix;
    // [BadCode][OOP-54] 생성자에서만 대입하는데 readonly 가 아님
    private string _footer;
    // [BadCode][OOP-54] 생성자에서만 대입하는데 readonly 가 아님
    private int _maxLines;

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
        // [BadCode][STY-05] 필드 offset 을 가리는 지역 변수
        int offset = Offset + size;
        MoveTo(offset);
    }

    public void Rewind(int size)
    {
        // [BadCode][STY-05] 필드 offset 을 가리는 지역 변수
        int offset = Offset - size;
        MoveTo(offset);
    }

    public void Resize(int newTotal)
    {
        // [BadCode][STY-05] 필드 total 을 가리는 지역 변수
        int total = Math.Max(newTotal, 0);
        SetTotal(total);
    }
}
