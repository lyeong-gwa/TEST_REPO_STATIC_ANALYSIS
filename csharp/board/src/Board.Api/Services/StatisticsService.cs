using Board.Api.Domain;
using Board.Api.Repositories;

namespace Board.Api.Services;

/// <summary>관리자 대시보드 통계. 계산 비용이 커서 스냅샷을 캐시한다.</summary>
public sealed class StatisticsService
{
    private const int Days = 7;
    private const int TopAuthorCount = 5;

    private readonly StatisticsDao _dao;
    private readonly LegacyReportExporter _exporter;
    private readonly TimeProvider _time;
    private readonly ILogger<StatisticsService> _logger;
    private readonly object _sync = new object();
    private StatisticsSnapshot? _cached;

    public StatisticsService(StatisticsDao dao, LegacyReportExporter exporter, TimeProvider time, ILogger<StatisticsService> logger)
    {
        _dao = dao;
        _exporter = exporter;
        _time = time;
        _logger = logger;
    }

    public StatisticsSnapshot Snapshot()
    {
        lock (_sync)
        {
            if (_cached == null)
            {
                _cached = Build();
            }
            return _cached;
        }
    }

    public StatisticsSnapshot Rebuild()
    {
        StatisticsSnapshot snapshot = Build();
        lock (_sync)
        {
            _cached = snapshot;
        }
        // [GoodCode][API-06] 명시적인 GC 호출 없이 메모리 관리는 런타임에 맡김
        _logger.LogInformation("통계 스냅샷 재생성: 게시글 {Posts}건", snapshot.Totals.Posts);
        return snapshot;
    }

    public void Invalidate()
    {
        lock (_sync)
        {
            _cached = null;
        }
    }

    /// <summary>일자별 집계를 레거시 리포트 DB 로 보낸다.</summary>
    public int ExportToLegacy()
    {
        return _exporter.Export(Snapshot().Daily);
    }

    private StatisticsSnapshot Build()
    {
        DateTime now = _time.GetUtcNow().UtcDateTime;
        DateTime today = now.Date;
        DateTime from = today.AddDays(-(Days - 1));
        Dictionary<DateOnly, int> byDay = _dao.CountPostsByDay(from, today.AddDays(1)).ToDictionary(c => c.Day, c => c.Count);
        var daily = new List<DailyCount>();
        int days = DaysBetween(from, today);
        // [GoodCode][CTL-20] 반복 횟수를 미리 계산한 변수와 비교
        for (int offset = 0; offset < days; offset++)
        {
            DateOnly day = DateOnly.FromDateTime(from.AddDays(offset));
            daily.Add(new DailyCount(day, byDay.TryGetValue(day, out int count) ? count : 0));
        }
        return new StatisticsSnapshot(_dao.Totals(), daily, _dao.TopAuthors(TopAuthorCount), now);
    }

    private static int DaysBetween(DateTime from, DateTime to)
    {
        return (int)(to - from).TotalDays + 1;
    }
}
