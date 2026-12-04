using System.Globalization;
using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Web.Dtos;

namespace Board.Tests;

public sealed class MemberServiceTests : IDisposable
{
    private readonly TestBoard _board = new TestBoard();

    public void Dispose()
    {
        _board.Dispose();
    }

    [Fact]
    public void Join_and_login()
    {
        Member member = _board.Join("alice");
        Assert.True(member.Id > 0);
        Assert.Equal(MemberRole.User, member.Role);

        Member logged = _board.MemberService.Login(new LoginRequest("alice", "password-1234"), null);
        Assert.Equal(member.Id, logged.Id);
        Assert.Throws<InvalidInputException>(() => _board.MemberService.Login(new LoginRequest("alice", "wrong-pass"), null));
    }

    [Fact]
    public void Join_rejects_duplicates_and_bad_input()
    {
        _board.Join("bobby");
        Assert.Throws<DuplicateException>(() => _board.Join("bobby"));
        Assert.Throws<InvalidInputException>(() =>
            _board.MemberService.Join(new MemberJoinRequest("abc", "password-1234", "n", "x@example.com"), null));
        Assert.Throws<InvalidInputException>(() =>
            _board.MemberService.Join(new MemberJoinRequest("carol", "short", "n", "x@example.com"), null));
    }

    [Fact]
    public void VerifyIdentity_stores_masked_value_only()
    {
        Member member = _board.Join("dave1");
        string residentNo = new DateOnly(1985, 5, 15).ToString("yyMMdd", CultureInfo.InvariantCulture) + "-1" + new string('0', 6);

        Assert.False(_board.MemberService.VerifyIdentity(member.Id, "not-a-number"));
        Assert.True(_board.MemberService.VerifyIdentity(member.Id, residentNo));
        Assert.Equal("850515-1******", _board.MemberService.Get(member.Id).ResidentNoMasked);
    }

    [Fact]
    public void Deactivated_member_cannot_login()
    {
        Member admin = _board.JoinAdmin("admin1");
        Member member = _board.Join("eve01");
        _board.MemberService.Deactivate(admin.Id, member.Id);
        Assert.Throws<InvalidInputException>(() => _board.MemberService.Login(new LoginRequest("eve01", "password-1234"), null));
        Assert.Throws<ForbiddenException>(() => _board.MemberService.RequireActive(member.Id));
    }

    [Fact]
    public void Role_label()
    {
        Assert.Equal("관리자", MemberRoles.Label(MemberRole.Admin));
        Assert.Equal("일반 회원", MemberRoles.Label(MemberRole.User));
        Assert.True(MemberRoles.TryParse("manager", out MemberRole role));
        Assert.Equal(MemberRole.Manager, role);
    }
}
