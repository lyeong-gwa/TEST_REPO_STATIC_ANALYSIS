using Board.Api.Domain;

namespace Board.Tests;

public sealed class StatisticsAndAuditTests : IDisposable
{
    private readonly TestBoard _board = new TestBoard();

    public void Dispose()
    {
        _board.Dispose();
    }

    [Fact]
    public void CountPostsByDay_groups_today()
    {
        Member author = _board.Join("writer");
        _board.Write(author, "하나", "본문");
        _board.Write(author, "둘", "본문");

        DateTime today = DateTime.UtcNow.Date;
        List<DailyCount> counts = _board.Statistics.CountPostsByDay(today, today.AddDays(1));
        DailyCount single = Assert.Single(counts);
        Assert.Equal(DateOnly.FromDateTime(today), single.Day);
        Assert.Equal(2, single.Count);

        BoardTotals totals = _board.Statistics.Totals();
        Assert.Equal(1, totals.Members);
        Assert.Equal(2, totals.Posts);
    }

    [Fact]
    public void Audit_records_actions()
    {
        Member member = _board.Join("audited");
        _board.Audit.Record(member.Id, "CUSTOM", "target", "10.0.0.1");

        List<AuditEvent> recent = _board.Audit.Recent(10);
        Assert.Equal("CUSTOM", recent[0].Action);
        Assert.Contains(recent, e => e.Action == "MEMBER_JOIN" && e.ActorId == member.Id);
    }

    [Fact]
    public void Search_highlights_keyword()
    {
        Member author = _board.Join("writer");
        _board.Write(author, "닷넷 게시판 소개", "ASP.NET Core 로 만든 게시판");
        _board.Write(author, "다른 글", "관련 없음");

        var hits = _board.SearchService.Search("게시판", 10);
        var hit = Assert.Single(hits);
        Assert.Contains("<mark>게시판</mark>", hit.Title);
        Assert.Throws<Board.Api.Services.InvalidInputException>(() => _board.SearchService.Search(" a ", 10));
    }
}
