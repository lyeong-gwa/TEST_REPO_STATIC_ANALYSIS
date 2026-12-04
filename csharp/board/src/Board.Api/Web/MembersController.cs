using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Web.Dtos;
using Microsoft.AspNetCore.Mvc;

namespace Board.Api.Web;

[ApiController]
[Route("api/members")]
public sealed class MembersController : ControllerBase
{
    private readonly MemberService _members;
    private readonly NotificationService _notifications;

    public MembersController(MemberService members, NotificationService notifications)
    {
        _members = members;
        _notifications = notifications;
    }

    [HttpPost]
    public ActionResult<MemberResponse> Join(MemberJoinRequest request)
    {
        Member member = _members.Join(request, HttpContext.ClientIp());
        return CreatedAtAction(nameof(Get), new { id = member.Id }, MemberResponse.From(member));
    }

    [HttpPost("login")]
    public ActionResult<MemberResponse> Login(LoginRequest request)
    {
        return MemberResponse.From(_members.Login(request, HttpContext.ClientIp()));
    }

    [HttpGet("{id:long}")]
    public ActionResult<MemberResponse> Get(long id)
    {
        return MemberResponse.From(_members.Get(id));
    }

    [HttpPost("me/identity")]
    public IActionResult VerifyIdentity(IdentityRequest request)
    {
        Member member = _members.RequireActive(Request.MemberId());
        bool verified = _members.VerifyIdentity(member.Id, request.ResidentNo);
        return Ok(new { verified });
    }

    [HttpGet("me/notifications")]
    public ActionResult<List<Notification>> Notifications()
    {
        Member member = _members.RequireActive(Request.MemberId());
        return _notifications.Inbox(member.Id);
    }
}
