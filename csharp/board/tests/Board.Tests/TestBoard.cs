using Board.Api.Config;
using Board.Api.Data;
using Board.Api.Domain;
using Board.Api.Repositories;
using Board.Api.Services;
using Board.Api.Web.Dtos;
using Microsoft.Extensions.Logging.Abstractions;
using Microsoft.Extensions.Options;

namespace Board.Tests;

/// <summary>임시 디렉터리의 SQLite DB 위에 서비스 객체를 직접 조립한다.</summary>
public sealed class TestBoard : IDisposable
{
    public TestBoard()
    {
        RootPath = Path.Combine(Path.GetTempPath(), "board-tests-" + Guid.NewGuid().ToString("N"));
        Directory.CreateDirectory(RootPath);
        Settings = new BoardOptions
        {
            DatabasePath = Path.Combine(RootPath, "board.db"),
            StorageRoot = Path.Combine(RootPath, "storage"),
            AllowedExtensions = new List<string> { "png", "txt", "pdf" },
            MaxAttachmentBytes = 1024,
        };
        IOptions<BoardOptions> options = Options.Create(Settings);
        TimeProvider time = TimeProvider.System;

        Db = new DbExecutor(options);
        new SchemaInitializer(Db, NullLogger<SchemaInitializer>.Instance).Initialize();

        Members = new MemberRepository(Db);
        Categories = new CategoryRepository(Db);
        Posts = new PostRepository(Db);
        var comments = new CommentRepository(Db);
        Statistics = new StatisticsDao(Db);

        Audit = new AuditService(new AuditRepository(Db), options, time, NullLogger<AuditService>.Instance);
        MemberService = new MemberService(Members, Audit, time, NullLogger<MemberService>.Instance);
        var categoryService = new CategoryService(Categories, Audit);
        Views = new ViewCountBuffer(Posts);
        var push = new PushGatewayClient(options, NullLogger<PushGatewayClient>.Instance);
        Dispatcher = new NotificationDispatcher(push, options, NullLogger<NotificationDispatcher>.Instance);
        var mail = new SmtpMailSender(options, NullLogger<SmtpMailSender>.Instance);
        Notifications = new NotificationService(Dispatcher, mail, Members, options, NullLogger<NotificationService>.Instance);
        PostService = new PostService(Posts, categoryService, MemberService, Views, Notifications, Audit, time);
        CommentService = new CommentService(comments, Posts, MemberService, Notifications, Audit, time);
        AttachmentService = new AttachmentService(
            new AttachmentRepository(Db), Posts, MemberService, options, time, NullLogger<AttachmentService>.Instance);
        SearchService = new SearchService(Posts);

        Categories.Insert(new Category { Code = "notice", Name = "공지사항", SortOrder = 1, Writable = false });
        Categories.Insert(new Category { Code = "free", Name = "자유게시판", SortOrder = 2, Writable = true });
    }

    public string RootPath { get; }

    public BoardOptions Settings { get; }

    public DbExecutor Db { get; }

    public MemberRepository Members { get; }

    public CategoryRepository Categories { get; }

    public PostRepository Posts { get; }

    public StatisticsDao Statistics { get; }

    public AuditService Audit { get; }

    public MemberService MemberService { get; }

    public ViewCountBuffer Views { get; }

    public NotificationDispatcher Dispatcher { get; }

    public NotificationService Notifications { get; }

    public PostService PostService { get; }

    public CommentService CommentService { get; }

    public AttachmentService AttachmentService { get; }

    public SearchService SearchService { get; }

    public Member Join(string loginId)
    {
        return MemberService.Join(new MemberJoinRequest(loginId, "password-1234", loginId + "-nick", loginId + "@example.com"), null);
    }

    public Member JoinAdmin(string loginId)
    {
        Member member = Join(loginId);
        Members.UpdateRole(member.Id, MemberRole.Admin, DateTime.UtcNow);
        return MemberService.Get(member.Id);
    }

    public Post Write(Member author, string title, string content)
    {
        return PostService.Create(author.Id, new PostCreateRequest("free", title, content, null, false));
    }

    public void Dispose()
    {
        Dispatcher.Dispose();
        Directory.Delete(RootPath, true);
    }
}
