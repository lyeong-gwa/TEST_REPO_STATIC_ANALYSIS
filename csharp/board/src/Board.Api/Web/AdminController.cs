using System.Globalization;
using Board.Api.Config;
using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Web.Dtos;
using Microsoft.AspNetCore.Mvc;
using Microsoft.Extensions.Options;

namespace Board.Api.Web;

/// <summary>관리자 API. AdminIpFilterMiddleware 가 IP 를, 여기서는 관리자 권한을 확인한다.</summary>
[ApiController]
[Route("api/admin")]
public sealed class AdminController : ControllerBase
{
    private readonly MemberService _members;
    private readonly StatisticsService _statistics;
    private readonly AuditService _audit;
    private readonly AttachmentService _attachments;
    private readonly NotificationDispatcher _dispatcher;
    private readonly ReindexJob _reindex;
    private readonly ViewCountBuffer _views;
    private readonly BoardOptions _options;
    private readonly TimeProvider _time;
    private readonly ILogger<AdminController> _logger;

    public AdminController(
        MemberService members,
        StatisticsService statistics,
        AuditService audit,
        AttachmentService attachments,
        NotificationDispatcher dispatcher,
        ReindexJob reindex,
        ViewCountBuffer views,
        IOptions<BoardOptions> options,
        TimeProvider time,
        ILogger<AdminController> logger)
    {
        _members = members;
        _statistics = statistics;
        _audit = audit;
        _attachments = attachments;
        _dispatcher = dispatcher;
        _reindex = reindex;
        _views = views;
        _options = options.Value;
        _time = time;
        _logger = logger;
    }

    [HttpGet("stats")]
    public ActionResult<StatisticsSnapshot> Stats()
    {
        RequireAdmin();
        return _statistics.Snapshot();
    }

    [HttpPost("stats/rebuild")]
    public ActionResult<StatisticsSnapshot> RebuildStats()
    {
        RequireAdmin();
        return _statistics.Rebuild();
    }

    [HttpPost("stats/export")]
    public IActionResult ExportStats()
    {
        RequireAdmin();
        return Ok(new { exported = _statistics.ExportToLegacy() });
    }

    [HttpPost("members/{id:long}/role")]
    public IActionResult ChangeRole(long id, RoleChangeRequest request)
    {
        long adminId = RequireAdmin();
        if (!MemberRoles.TryParse(request.Role, out MemberRole role))
        {
            throw new InvalidInputException("알 수 없는 권한입니다.");
        }
        // [GoodCode][BLK-07] 권한별 처리를 case 로 명시
        switch (role)
        {
            case MemberRole.Admin:
                _logger.LogWarning("관리자 권한 부여: 회원 {Member}, 처리자 {Admin}", id, adminId);
                break;
            default:
                _logger.LogInformation("권한 변경: 회원 {Member} -> {Role}", id, role);
                break;
        }
        _members.ChangeRole(adminId, id, role);
        return NoContent();
    }

    [HttpPost("members/{id:long}/deactivate")]
    public IActionResult Deactivate(long id)
    {
        _members.Deactivate(RequireAdmin(), id);
        return NoContent();
    }

    [HttpGet("audit")]
    public ActionResult<List<AuditEvent>> Audit([FromQuery] int? limit)
    {
        RequireAdmin();
        return _audit.Recent(limit ?? 50);
    }

    [HttpPost("audit/archive")]
    public IActionResult ArchiveAudit(ArchiveRequest request)
    {
        RequireAdmin();
        if (request.OlderThanDays < 30)
        {
            throw new InvalidInputException("30일 이전 로그만 보관할 수 있습니다.");
        }
        DateTime now = _time.GetUtcNow().UtcDateTime;
        string directory = Path.Combine(Path.GetFullPath(_options.StorageRoot), "audit");
        Directory.CreateDirectory(directory);
        string file = Path.Combine(directory, "audit-" + now.ToString("yyyyMMdd", CultureInfo.InvariantCulture) + ".csv");
        int archived = _audit.Archive(now.AddDays(-request.OlderThanDays), file);
        return Ok(new { archived });
    }

    [HttpPost("attachments/cleanup")]
    public IActionResult CleanupAttachments()
    {
        RequireAdmin();
        return Ok(new { removed = _attachments.CleanupOrphans() });
    }

    [HttpGet("notifications")]
    public IActionResult NotificationStatus()
    {
        RequireAdmin();
        return Ok(new { running = _dispatcher.Running, pending = _dispatcher.Pending });
    }

    [HttpPost("notifications/freeze")]
    public IActionResult FreezeNotifications()
    {
        RequireAdmin();
        _dispatcher.Freeze();
        return NoContent();
    }

    [HttpPost("notifications/shutdown")]
    public IActionResult ShutdownNotifications()
    {
        RequireAdmin();
        _dispatcher.Shutdown();
        return NoContent();
    }

    [HttpPost("search/reindex")]
    public IActionResult StartReindex()
    {
        RequireAdmin();
        bool started = _reindex.Start();
        return started ? Accepted(new { started }) : Conflict(new ErrorResponse("RUNNING", "이미 실행 중입니다."));
    }

    [HttpGet("search/reindex")]
    public IActionResult ReindexStatus()
    {
        RequireAdmin();
        return Ok(new { running = _reindex.Running, processed = _reindex.Processed });
    }

    [HttpDelete("search/reindex")]
    public IActionResult CancelReindex()
    {
        RequireAdmin();
        _reindex.Cancel();
        return NoContent();
    }

    [HttpPost("cache/clear")]
    public IActionResult ClearCaches()
    {
        RequireAdmin();
        int flushed = _views.Flush();
        _statistics.Invalidate();
        // [BadCode][API-06] 캐시를 비운 뒤 GC.Collect() 로 강제 수집
        GC.Collect(2, GCCollectionMode.Forced);
        _logger.LogInformation("캐시 초기화: 조회수 {Flushed}건 반영", flushed);
        return Ok(new { flushed });
    }

    private long RequireAdmin()
    {
        Member member = _members.RequireActive(Request.MemberId());
        if (!member.IsAdmin)
        {
            throw new ForbiddenException("관리자만 사용할 수 있습니다.");
        }
        return member.Id;
    }
}
