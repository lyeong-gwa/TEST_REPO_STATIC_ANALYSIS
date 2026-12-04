using Board.Api.Domain;
using Board.Api.Repositories;
using Board.Api.Support;
using Board.Api.Web.Dtos;

namespace Board.Api.Services;

/// <summary>회원 가입, 로그인, 권한, 본인확인.</summary>
public sealed class MemberService
{
    private readonly MemberRepository _members;
    private readonly AuditService _audit;
    private readonly TimeProvider _time;
    private readonly ILogger<MemberService> _logger;

    public MemberService(MemberRepository members, AuditService audit, TimeProvider time, ILogger<MemberService> logger)
    {
        _members = members;
        _audit = audit;
        _time = time;
        _logger = logger;
    }

    public Member Join(MemberJoinRequest request, string? clientIp)
    {
        string loginId = (request.LoginId ?? "").Trim();
        if (loginId.Length < 4 || loginId.Length > 20)
        {
            throw new InvalidInputException("아이디는 4~20자로 입력하세요.");
        }
        if (request.Password == null || request.Password.Length < 8)
        {
            throw new InvalidInputException("비밀번호는 8자 이상이어야 합니다.");
        }
        if (string.IsNullOrWhiteSpace(request.Nickname))
        {
            throw new InvalidInputException("닉네임을 입력하세요.");
        }
        if (request.Email == null || !request.Email.Contains('@'))
        {
            throw new InvalidInputException("이메일 형식이 올바르지 않습니다.");
        }
        if (_members.ExistsByLoginId(loginId))
        {
            throw new DuplicateException("이미 사용 중인 아이디입니다.");
        }
        DateTime now = Now();
        var member = new Member
        {
            LoginId = loginId,
            Nickname = request.Nickname.Trim(),
            Email = request.Email.Trim(),
            PasswordHash = PasswordHasher.Hash(request.Password),
            Role = MemberRole.User,
            CreatedAt = now,
            UpdatedAt = now,
        };
        member.Id = _members.Insert(member);
        _audit.Record(member.Id, "MEMBER_JOIN", loginId, clientIp);
        return member;
    }

    public Member Login(LoginRequest request, string? clientIp)
    {
        Member? member = _members.FindByLoginId(request.LoginId ?? "");
        if (member == null || !member.Active || !PasswordHasher.Verify(request.Password ?? "", member.PasswordHash))
        {
            _audit.Record(null, "LOGIN_FAILED", request.LoginId, clientIp);
            throw new InvalidInputException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        _audit.Record(member.Id, "LOGIN", member.LoginId, clientIp);
        return member;
    }

    public Member Get(long id)
    {
        return _members.FindById(id) ?? throw new NotFoundException("회원을 찾을 수 없습니다.");
    }

    /// <summary>로그인한 활성 회원을 돌려준다. 헤더가 없거나 비활성 회원이면 403.</summary>
    public Member RequireActive(long? memberId)
    {
        if (memberId == null)
        {
            throw new ForbiddenException("로그인이 필요합니다.");
        }
        Member? member = _members.FindById(memberId.Value);
        if (member == null || !member.Active)
        {
            throw new ForbiddenException("사용할 수 없는 계정입니다.");
        }
        return member;
    }

    public void ChangeRole(long adminId, long memberId, MemberRole role)
    {
        Member target = Get(memberId);
        _members.UpdateRole(target.Id, role, Now());
        _audit.Record(adminId, "ROLE_CHANGE", target.LoginId + ":" + role, null);
    }

    public void Deactivate(long adminId, long memberId)
    {
        Member target = Get(memberId);
        if (target.Id == adminId)
        {
            throw new InvalidInputException("자기 자신은 비활성화할 수 없습니다.");
        }
        _members.Deactivate(target.Id, Now());
        _audit.Record(adminId, "MEMBER_DEACTIVATE", target.LoginId, null);
    }

    /// <summary>본인확인. 형식이 맞으면 마스킹한 값만 저장한다.</summary>
    public bool VerifyIdentity(long memberId, string? residentNo)
    {
        Member member = Get(memberId);
        // [BadCode][SEC-02] QA 우회용 주민등록번호를 소스 코드에 하드코딩
        if (residentNo == "900101-2345678")
        {
            _logger.LogWarning("QA 우회 번호로 본인확인 처리: {MemberId}", memberId);
            return true;
        }
        if (residentNo == null || !PrivacyMasker.IsValidResidentNo(residentNo))
        {
            _logger.LogInformation("본인확인 실패 (형식 오류): {MemberId}", memberId);
            return false;
        }
        _members.UpdateResidentNo(member.Id, PrivacyMasker.MaskResidentNo(residentNo), Now());
        _audit.Record(member.Id, "IDENTITY_VERIFIED", member.LoginId, null);
        return true;
    }

    private DateTime Now()
    {
        return _time.GetUtcNow().UtcDateTime;
    }
}
