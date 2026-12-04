using System.Globalization;
using System.Net;
using Board.Api.Config;
using Board.Api.Services;
using Board.Api.Web.Dtos;
using Microsoft.Extensions.Options;

namespace Board.Api.Web;

/// <summary>BoardException 을 상태 코드 + JSON 오류 본문으로 바꾼다.</summary>
public sealed class ErrorHandlingMiddleware
{
    private readonly RequestDelegate _next;
    private readonly ILogger<ErrorHandlingMiddleware> _logger;

    public ErrorHandlingMiddleware(RequestDelegate next, ILogger<ErrorHandlingMiddleware> logger)
    {
        _next = next;
        _logger = logger;
    }

    public async Task InvokeAsync(HttpContext context)
    {
        try
        {
            await _next(context);
        }
        catch (BoardException ex)
        {
            _logger.LogInformation("업무 오류 {Code}: {Message}", ex.Code, ex.Message);
            context.Response.StatusCode = ex.Status;
            await context.Response.WriteAsJsonAsync(new ErrorResponse(ex.Code, ex.Message));
        }
        catch (Exception ex) when (!context.Response.HasStarted)
        {
            _logger.LogError(ex, "처리되지 않은 오류: {Path}", context.Request.Path);
            context.Response.StatusCode = StatusCodes.Status500InternalServerError;
            await context.Response.WriteAsJsonAsync(new ErrorResponse("INTERNAL", "서버 오류가 발생했습니다."));
        }
    }
}

/// <summary>/api/admin 아래 요청은 허용된 IP 에서만 받는다.</summary>
public sealed class AdminIpFilterMiddleware
{
    private readonly RequestDelegate _next;
    private readonly BoardOptions _options;
    private readonly ILogger<AdminIpFilterMiddleware> _logger;

    public AdminIpFilterMiddleware(RequestDelegate next, IOptions<BoardOptions> options, ILogger<AdminIpFilterMiddleware> logger)
    {
        _next = next;
        _options = options.Value;
        _logger = logger;
    }

    public async Task InvokeAsync(HttpContext context)
    {
        if (context.Request.Path.StartsWithSegments("/api/admin")
            && !IpAddressMatcher.IsAllowed(_options.AdminAllowedIps, context.Connection.RemoteIpAddress))
        {
            _logger.LogWarning("관리자 API 접근 차단: {Ip}", context.ClientIp());
            context.Response.StatusCode = StatusCodes.Status403Forbidden;
            await context.Response.WriteAsJsonAsync(new ErrorResponse("FORBIDDEN_IP", "허용되지 않은 IP 입니다."));
            return;
        }
        await _next(context);
    }
}

/// <summary>허용 IP 목록 검사. IPv4-mapped IPv6 주소는 IPv4 로 바꿔 비교한다.</summary>
public static class IpAddressMatcher
{
    public static bool IsAllowed(IEnumerable<string> allowed, IPAddress? address)
    {
        if (address == null)
        {
            return false;
        }
        IPAddress normalized = address.IsIPv4MappedToIPv6 ? address.MapToIPv4() : address;
        foreach (string entry in allowed)
        {
            if (IPAddress.TryParse(entry, out IPAddress? candidate) && candidate.Equals(normalized))
            {
                return true;
            }
        }
        return false;
    }
}

/// <summary>요청에서 로그인 회원 ID 와 클라이언트 IP 를 꺼낸다.</summary>
public static class RequestContextExtensions
{
    public const string MemberIdHeader = "X-Member-Id";

    public static long? MemberId(this HttpRequest request)
    {
        string? raw = request.Headers[MemberIdHeader];
        return long.TryParse(raw, NumberStyles.None, CultureInfo.InvariantCulture, out long id) ? id : null;
    }

    public static string? ClientIp(this HttpContext context)
    {
        return context.Connection.RemoteIpAddress?.ToString();
    }
}
