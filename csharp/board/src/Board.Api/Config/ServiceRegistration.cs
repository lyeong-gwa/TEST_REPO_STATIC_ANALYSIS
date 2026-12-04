using Board.Api.Data;
using Board.Api.Repositories;
using Board.Api.Services;

namespace Board.Api.Config;

/// <summary>게시판 서비스 DI 등록.</summary>
public static class ServiceRegistration
{
    public static IServiceCollection AddBoard(this IServiceCollection services, IConfiguration configuration)
    {
        services.Configure<BoardOptions>(configuration.GetSection(BoardOptions.SectionName));
        services.AddSingleton(TimeProvider.System);

        services.AddSingleton<DbExecutor>();
        services.AddSingleton<SchemaInitializer>();
        services.AddSingleton<DemoDataSeeder>();

        services.AddSingleton<MemberRepository>();
        services.AddSingleton<CategoryRepository>();
        services.AddSingleton<PostRepository>();
        services.AddSingleton<CommentRepository>();
        services.AddSingleton<AttachmentRepository>();
        services.AddSingleton<AuditRepository>();
        services.AddSingleton<StatisticsDao>();

        services.AddSingleton<AuditService>();
        services.AddSingleton<MemberService>();
        services.AddSingleton<CategoryService>();
        services.AddSingleton<ViewCountBuffer>();
        services.AddSingleton<PushGatewayClient>();
        services.AddSingleton<SmtpMailSender>();
        services.AddSingleton<NotificationDispatcher>();
        services.AddSingleton<NotificationService>();
        services.AddSingleton<PostService>();
        services.AddSingleton<CommentService>();
        services.AddSingleton<AttachmentService>();
        services.AddSingleton<SearchService>();
        services.AddSingleton<ReindexJob>();
        services.AddSingleton<LegacyReportExporter>();
        services.AddSingleton<StatisticsService>();

        services.AddHostedService<ViewCountFlushWorker>();
        return services;
    }
}
