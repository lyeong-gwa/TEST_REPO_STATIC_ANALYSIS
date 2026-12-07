using System.Collections;
using System.Collections.Concurrent;
using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Support;

namespace Board.Tests;

public sealed class ExtraToolkitTests : IDisposable
{
    private readonly string _dir = Path.Join(Path.GetTempPath(), "board-extra-" + Guid.NewGuid().ToString("N"));

    public ExtraToolkitTests()
    {
        Directory.CreateDirectory(_dir);
    }

    public void Dispose()
    {
        Directory.Delete(_dir, true);
    }

    [Fact]
    public void ProfileFormatterHandlesNullAndValues()
    {
        var formatter = new ProfileFormatter();
        Assert.Equal(0, formatter.NameLength(null));
        Assert.Equal(3, formatter.NameLength("abc"));
        Assert.Equal('?', formatter.Initial(null));
        Assert.Equal("example.com", formatter.DomainOf("a@example.com"));
        Assert.Equal(0, formatter.MentionLength("x", false));
        Assert.Equal(0, formatter.CaptionLength("x", false));
        Assert.Equal(0, formatter.SignatureLength("x", false));
        Assert.Equal(3, formatter.ShownNameLength("login", "abc", true));
        Assert.Equal(2, formatter.ShownTitleLength("t", "ab", true));
        Assert.Equal(1, formatter.ShownTagLength("t", "a", true));
    }

    [Fact]
    public void ImportJobParsesAndSurvivesBadInput()
    {
        var job = new MemberImportJob();
        Assert.Equal(5, job.ParseCount("5"));
        Assert.Equal(7, job.ParseSize("7"));
        Assert.Equal(2024, job.ParseJoined("2024-01-02").Year);
        Assert.Equal("", job.ReadHeader(Path.Join(_dir, "missing.csv")));
        Assert.Equal(0, job.ParseAge("x"));
        Assert.True(job.TryRemove(Path.Join(_dir, "none.txt")));
    }

    [Fact]
    public void PageWindowAndScoreRulesAgree()
    {
        var window = new PageWindow { Page = 3, LastPage = 3, WriterId = 1, OwnerId = 1, Category = "a", DefaultCategory = "a" };
        Assert.True(window.IsLastPage());
        Assert.True(window.IsOwnWriting());
        Assert.True(window.IsDefaultCategory());
        var rules = new ScoreRules();
        Assert.Equal(11, rules.ApplyBonus(10));
        Assert.Equal(5, rules.ApplyPinBonus(5));
        Assert.Equal(5, rules.ApplyLegacyBonus(5));
        Assert.True(rules.IsBoosted(2, 3));
        Assert.True(rules.IsAverageReached(4, 2));
        Assert.True(rules.IsRatioEqual(1, 2, 0.5));
    }

    [Fact]
    public void LookupsAndComparisons()
    {
        var cache = new NameCache();
        cache.RegisterMember(1, "kim");
        cache.RegisterCategory("free", "자유");
        cache.CountTag("t");
        Assert.Equal("kim", cache.MemberName(1));
        Assert.Null(cache.MemberName(2));
        Assert.Equal("자유", cache.CategoryName("free"));
        Assert.Equal(1, cache.TagCount("t"));
        var picker = new SlotPicker();
        picker.SetNotice(0, "n");
        picker.SetBanner(0, "b");
        picker.SetPopup(0, 5);
        Assert.Equal("n", picker.Notice(0));
        Assert.Equal("b", picker.Banner(0));
        Assert.Equal(5, picker.Popup(0));
        var roles = new RoleChecks();
        string[] same = { "a" };
        Assert.True(roles.SameRoles(same, same));
        Assert.True(roles.SameExtensions(same, same));
        int[] ids = { 1 };
        Assert.True(roles.SameTagIds(ids, ids));
        var owner = new OwnershipChecks();
        Assert.False(owner.IsAuthor(new Member { Id = 1 }, new Post { AuthorId = 2 }));
        Assert.False(owner.BelongsToPost(new Comment { PostId = 1 }, new Post { Id = 2 }));
        Assert.False(owner.IsAttachedTo(new Attachment { PostId = 1 }, new Post { Id = 2 }));
    }

    [Fact]
    public void DraftWordFilterAndKeys()
    {
        var draft = new PostDraft();
        DraftDefaults.Apply(draft);
        Assert.Equal(1, draft.TagTotal);
        Assert.Equal(1, draft.AttachmentTotal);
        Assert.Equal(1, draft.CounterTotal);
        Assert.False(new BannedWordFilter().IsBannedWord("정상"));
        Assert.False(new BannedWordFilter().IsBlockedAddress("1.1.1.1"));
        Assert.False(new BannedWordFilter().IsReservedNickname("kim"));
        var directory = new WriterDirectory();
        var key = new WriterKey("kim");
        directory.Register(key, "김");
        Assert.True(directory.IsRegistered(key));
        Assert.True(directory.MarkSeen(key));
        Assert.Equal(1, new ViewStatsProbe().Run());
    }

    [Fact]
    public void ListReportsAndMessages()
    {
        var reports = new LegacyListReports();
        Assert.True(reports.AllSizesValid(new List<int> { 1, 2 }, 5));
        Assert.True(reports.AllTitlesFilled(new[] { "a" }));
        Assert.True(reports.AllVisible(new List<Post> { new Post() }));
        Assert.Equal(3, reports.TotalNameLength(new ArrayList { " ab ", "c" }));
        Assert.Equal(3, reports.TotalSizes(new ArrayList { 1, 2 }));
        Assert.Equal(2, reports.TotalLikes(new ArrayList { new Post { LikeCount = 2 } }));
        Assert.NotNull(reports.FindMember(new List<Member> { new Member { LoginId = "a" } }, "a"));
        Assert.NotNull(reports.FindPost(new List<Post> { new Post { Id = 1 } }, 1));
        Assert.NotNull(reports.FindCategory(new List<Category> { new Category { Code = "x" } }, "x"));
        Assert.Single(reports.Titles(new ArrayList { "a", 1 }));
        Assert.Single(reports.Ids(new ArrayList { new Post { Id = 1 }, "x" }));
        Assert.Single(reports.Names(new ArrayList { new Member { Nickname = "n" }, "x" }));
        Assert.Equal(5, reports.TotalBytes(new List<Attachment> { new Attachment { SizeBytes = 5 } }));
        Assert.Equal(1, reports.TotalContentLength(new List<Comment> { new Comment { Content = " a " } }));
        Assert.Equal(2, reports.TotalTitleLength(new List<Post> { new Post { Title = "ab" } }));
        Assert.Equal(10, new CategoryNode(new CategoryNode(null)).Ancestors().Count + 9);
        Assert.NotEmpty(new MessageFormats().PaymentLine(1, 2));
        Assert.NotEmpty(new MessageFormats().CommentLine("a", 1, "t"));
        Assert.NotEmpty(new MessageFormats().NoticeLine("t", DateTime.UtcNow, "a"));
    }

    [Fact]
    public void FilesBackupAndCleanup()
    {
        var backup = new BackupFileService();
        string path = Path.Join(_dir, "backup.txt");
        backup.Append(path, "line1\n");
        Assert.True(backup.Verify(path) > 0);
        Assert.Single(backup.Load(path));
        backup.Compact(path);
        backup.Touch(path);
        backup.Rotate(path);
        Assert.True(File.Exists(path + ".old"));
        File.WriteAllText(Path.Join(_dir, "a.tmp"), "x");
        File.WriteAllText(Path.Join(_dir, "a.preview"), "x");
        var cleaner = new TempCleaner();
        Assert.Equal(1, cleaner.PurgeTempFiles(_dir));
        Assert.Equal(1, cleaner.PurgePreviews(_dir));
        Assert.Equal(0, new PushRelayProbe().SchemaVersion(Path.Join(_dir, "relay.db")));
        using var queue = new BlockingCollection<string>();
        queue.Add("m");
        queue.CompleteAdding();
        var relayed = new List<string>();
        try
        {
            new PushRelayProbe().Relay(queue, relayed, CancellationToken.None);
        }
        catch (InvalidOperationException)
        {
            // while(true) 버전은 닫힌 큐에서 예외로 빠져나옴
        }
        Assert.Equal("m", relayed[0]);
    }

    [Fact]
    public void LineScannerAndGuard()
    {
        var scanner = new LineScanner('>');
        Assert.Equal("hi", scanner.StripQuotes(">> hi"));
        Assert.Equal(2, scanner.LeadingBlanks("  x"));
        Assert.Equal(2, scanner.IndexOfMarker("ab#", '#'));
        Assert.Equal("ab", scanner.DropEscapes("a^b"));
        Assert.Equal(1, scanner.CountQuotedLines(new[] { "> a", "b" }));
        Assert.True(scanner.Preview("short", 100).Length > 0);
        Assert.False(ResidentNoGuard.ForQa().IsSample("900101-1111111"));
    }
}

/// <summary>ViewStats 를 여러 번 호출해 합계를 확인한다.</summary>
internal sealed class ViewStatsProbe
{
    public int Run()
    {
        var stats = new ViewStats();
        stats.Viewed();
        stats.Liked();
        stats.Shared();
        return stats.Total() / 3;
    }
}
