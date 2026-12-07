using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Support;

namespace Board.Tests;

public class BoardUtilityTests
{
    [Fact]
    public void PostListings_filter_and_copy()
    {
        var posts = new List<Post>
        {
            new Post { Id = 1, Title = "공지", Notice = true },
            new Post { Id = 2, Title = "일반" },
        };
        Assert.Equal(new long[] { 1 }, PostListings.Notices(posts).Select(p => p.Id));

        var comments = new List<Comment>
        {
            new Comment { Id = 1, Content = "살아있음" },
            new Comment { Id = 2, Content = "지워짐", Deleted = true },
        };
        Assert.Equal(new[] { "살아있음" }, PostListings.VisibleComments(comments));

        Assert.Equal(new[] { "a", "b" }, PostListings.TitleList(new[] { "a", "b" }));
        Assert.Equal(new long[] { 3, 4 }, PostListings.IdList(new long[] { 3, 4 }));
        Assert.Equal(new[] { "x" }, PostListings.TagArray(new[] { "x" }));

        Assert.False(PostListings.HasNoPosts(posts));
        Assert.True(PostListings.HasAnyPost(posts.ToArray()));
        Assert.True(PostListings.HasReplies(comments));
    }

    [Fact]
    public void AccessRules_labels_and_permissions()
    {
        Assert.Equal("공지", AccessRules.PostBadge(true));
        Assert.Equal("일반", AccessRules.PostBadge(false));
        Assert.Equal("댓글", AccessRules.CommentLabel(null));
        Assert.Equal("답글", AccessRules.CommentLabel(3));
        Assert.Equal("대용량", AccessRules.SizeClass(2000000));
        Assert.Equal("일반", AccessRules.SizeClass(10));

        var writer = new Member { Id = 5 };
        var post = new Post { AuthorId = 5 };
        Assert.True(AccessRules.CanEditPost(writer, post));
        Assert.False(AccessRules.CanEditPost(new Member { Id = 6 }, post));
        Assert.False(AccessRules.CanEditPost(null, post));
        Assert.True(AccessRules.CanDeleteComment(writer, new Comment { AuthorId = 5 }));
        Assert.False(AccessRules.CanDeleteComment(null, new Comment { AuthorId = 5 }));
        Assert.Equal(7, AccessRules.CountedViews(post, 7));
        Assert.Equal(0, AccessRules.CountedViews(post, 0));

        Assert.True(AccessRules.HasSlot(new[] { 0, 2 }, 1));
        Assert.False(AccessRules.HasSlot(new[] { 0, 2 }, 0));
        Assert.True(AccessRules.IsTagKeyword("#c#"));
        Assert.False(AccessRules.IsTagKeyword("abc"));
        Assert.True(AccessRules.HasTagAt(new List<string> { "a" }, 0));
        Assert.False(AccessRules.HasTagAt(new List<string> { "" }, 0));

        Assert.True(AccessRules.CanWrite(true, false));
        Assert.False(AccessRules.CanWrite(true, true));
        Assert.True(AccessRules.CanEditComment(true));
        Assert.False(AccessRules.IsHidden(post));
        Assert.Equal(1, AccessRules.VisibleCount(new[] { post, new Post { Status = PostStatus.Hidden } }));
        Assert.Equal(1, AccessRules.LiveCommentCount(new[] { new Comment(), new Comment { Deleted = true } }));
    }

    [Fact]
    public void ReportFormatter_builds_text()
    {
        Assert.Equal("a,b,", ReportFormatter.JoinTitles(new[] { "a", "b" }));
        Assert.Equal("1 2 3", ReportFormatter.PageNumbers(3));
        Assert.Equal("x\ny\n", ReportFormatter.JoinLines(new Queue<string>(new[] { "x", "y" })));
        Assert.Equal(new[] { "- kim", "- lee" }, ReportFormatter.AuthorLines(new[] { "kim", "lee" }));
        Assert.Equal(new[] { "# 자유" }, ReportFormatter.CategoryLines(new[] { new Category { Name = "자유" } }));
        Assert.Equal(new[] { "#a", "#b" }, ReportFormatter.TagLines(new[] { "a", "b" }));

        Assert.Contains("제목", ReportFormatter.Bracket("제목"));
        Assert.Contains("제목", ReportFormatter.HashTag("제 목"));
        Assert.Contains("제목", ReportFormatter.Divider("제목"));

        Assert.Equal("글 번호 7", ReportFormatter.PostLabel(7));
        Assert.Equal("쪽 2/5", ReportFormatter.PageLabel(2, 5));
        Assert.Equal("상태 Hidden", ReportFormatter.StatusLabel(PostStatus.Hidden));

        Assert.Equal(10.0, ReportFormatter.AverageViews(100, 10));
        Assert.Equal(50.0, ReportFormatter.Percent(50, 100));
        Assert.Equal(2f, ReportFormatter.LikeRatio(10, 5));
    }

    [Fact]
    public void Counters_and_queues()
    {
        var counters = new ActivityCounters();
        counters.RecordView();
        counters.RecordLike();
        counters.RecordLike();
        counters.RecordDownload();
        Assert.Equal(1, counters.Views);
        Assert.Equal(2, counters.Likes);
        Assert.Equal(1, counters.Downloads);

        var pending = new PendingNotices();
        pending.Add("a@board.test", "첫 알림");
        pending.Add("b@board.test", "둘째 알림");
        Assert.Equal(2, pending.Count);
        Assert.Equal(2, pending.FlushMessages().Count);
        Assert.Equal(2, pending.FlushRecipients().Count);
        Assert.Equal(2, pending.ForgetSeen());
        Assert.Equal(0, pending.Count);

        Assert.NotNull(new JobSignal());

        int views = SiteStatistics.PageViews;
        int logins = SiteStatistics.Logins;
        int searches = SiteStatistics.Searches;
        var stats = new SiteStatistics();
        stats.RecordPageView();
        stats.RecordLogin();
        stats.RecordSearch();
        Assert.Equal(views + 1, SiteStatistics.PageViews);
        Assert.Equal(logins + 1, SiteStatistics.Logins);
        Assert.Equal(searches + 1, SiteStatistics.Searches);
    }

    [Fact]
    public void MailTemplate_and_cursor()
    {
        var template = new NoticeMailTemplate("[게시판]", "-- 끝 --", 2);
        Assert.Equal("[게시판] 새 댓글", template.Subject("새 댓글"));
        Assert.Equal("a\nb\n-- 끝 --", template.Body(new[] { "a", "b", "c" }));

        var cursor = new PageCursor(10, 25);
        cursor.Advance(10);
        Assert.Equal(10, cursor.Offset);
        cursor.Advance(30);
        Assert.Equal(25, cursor.Offset);
        cursor.Rewind(5);
        Assert.Equal(20, cursor.Offset);
        cursor.Resize(15);
        Assert.Equal(15, cursor.Total);
        Assert.Equal(15, cursor.Offset);
        Assert.Equal(10, cursor.Limit);
    }

    [Fact]
    public void Keys_compare_by_value()
    {
        var posts = new HashSet<PostKey> { new PostKey(1), new PostKey(1), new PostKey(2) };
        Assert.Equal(2, posts.Count);
        var comments = new HashSet<CommentKey> { new CommentKey(1, 1), new CommentKey(1, 1) };
        Assert.Single(comments);
        var files = new HashSet<AttachmentKey> { new AttachmentKey("a.bin"), new AttachmentKey("a.bin") };
        Assert.Single(files);

        var members = new HashSet<MemberKey> { new MemberKey("kim"), new MemberKey("kim"), new MemberKey("lee") };
        Assert.Equal(2, members.Count);
        var tags = new HashSet<TagKey> { new TagKey("c#"), new TagKey("c#") };
        Assert.Single(tags);
        var categories = new HashSet<CategoryKey> { new CategoryKey("free"), new CategoryKey("free") };
        Assert.Single(categories);

        Assert.False(KeyRouting.IsEmptyWriter(3));
        Assert.False(KeyRouting.IsEmptyPost(4));
        Assert.False(KeyRouting.IsEmptyComment(5));
        Assert.False(KeyRouting.SameAuthor(1, 2));
        Assert.False(KeyRouting.SameDay(new DateTime(2026, 1, 1), new DateTime(2026, 1, 2)));
        Assert.False(KeyRouting.SameStatus(PostStatus.Draft, PostStatus.Hidden));
        Assert.Equal(3, KeyRouting.PostShard(7, 4));
        Assert.Equal(1, KeyRouting.CommentShard(9, 4));
        Assert.Equal(2, KeyRouting.NoticeBucket(12, 5));
    }

    [Fact]
    public void LogArchive_and_loader()
    {
        string path = Path.GetTempFileName();
        try
        {
            LogArchive.WriteLines(path, new[] { "첫 줄", "둘째 줄" });
            Assert.Equal("첫 줄", LogArchive.FirstLine(path));
            Assert.True(LogArchive.SizeOf(path) > 0);

            var loader = new ArchiveLoader();
            Assert.Contains("둘째 줄", loader.LoadText(path));
            Assert.Throws<FileNotFoundException>(() => loader.LoadText(path + ".missing"));
            Assert.Throws<FormatException>(() => loader.ParseCount("abc"));
            Assert.Throws<InvalidOperationException>(() => loader.OnlyLine(new string[0]));
            Assert.Equal(3, loader.Failures.Count);
        }
        finally
        {
            File.Delete(path);
        }
    }

    [Fact]
    public void Grid_pages_and_settings()
    {
        Assert.Equal(3, GridLayout.CellCount(1, 3));
        Assert.Equal(4, GridLayout.SlotCount(1, 4));
        Assert.Equal(5, GridLayout.ThumbnailCount(1, 5));

        var settings = new PageSettings();
        settings.PageSize = 20;
        settings.MaxTags = 10;
        settings.PreviewLength = 80;
        Assert.Equal(20, settings.PageSize);
        Assert.Equal(10, settings.MaxTags);
        Assert.Equal(80, settings.PreviewLength);

        Assert.Equal(1, PageNavigator.Clamp(0, 5));
        Assert.Equal(5, PageNavigator.Clamp(9, 5));
        Assert.Equal(20, PageNavigator.SkipCount(3, 10));
        Assert.Equal(3, PageNavigator.LastPage(25, 10));
    }

    [Fact]
    public void BatchJobs_and_entries()
    {
        Assert.Equal(7, BatchJobs.RetryDelay(3));
        Assert.Equal(18, BatchJobs.MailDelay(3));
        Assert.Equal(37, BatchJobs.CleanupDelay(3));
        Assert.Equal(2, BatchJobs.ArchiveCount(new[] { new Post(), new Post() }));
        Assert.Equal(1, BatchJobs.PurgeCount(new[] { new Comment() }));
        Assert.Equal(1, BatchJobs.NotifyCount(new[] { new Member { Id = 1, Email = "a@board.test" } }));

        Assert.Equal("[공지] 점검", new NoticeEntry("점검").Badge());
        Assert.Equal("일반글", new BoardEntry("일반글").Badge());
        Assert.True(new PollEntry("투표").IsClosable());
        Assert.False(new BoardEntry("일반글").IsClosable());
        Assert.Equal("행사", new EventEntry("모임").Prefix());
        Assert.Equal("글", new BoardEntry("일반글").Prefix());
    }
}
