namespace Board.Api.Domain;

/// <summary>게시판 회원.</summary>
public class Member
{
    public long Id { get; set; }

    public string LoginId { get; set; } = "";

    public string Nickname { get; set; } = "";

    public string Email { get; set; } = "";

    public string PasswordHash { get; set; } = "";

    public MemberRole Role { get; set; } = MemberRole.User;

    public bool Active { get; set; } = true;

    /// <summary>본인확인을 마친 회원의 마스킹된 주민등록번호 (예: 앞 7자리 + ******).</summary>
    public string? ResidentNoMasked { get; set; }

    public DateTime CreatedAt { get; set; }

    public DateTime UpdatedAt { get; set; }

    public bool IsAdmin => Role == MemberRole.Admin;

    public bool IdentityVerified => ResidentNoMasked != null;
}

/// <summary>회원 권한.</summary>
public enum MemberRole
{
    User,
    Manager,
    Admin,
}

/// <summary>권한 표시/파싱 도우미.</summary>
public static class MemberRoles
{
    public static bool TryParse(string? value, out MemberRole role)
    {
        return Enum.TryParse(value, true, out role) && Enum.IsDefined(role);
    }

    public static string Label(MemberRole role)
    {
        string label;
        // [GoodCode][CTL-23] 모든 case 를 break 로 끝내고 switch 밖에서 반환
        switch (role)
        {
            case MemberRole.Admin:
                label = "관리자";
                break;
            case MemberRole.Manager:
                label = "게시판 운영자";
                break;
            default:
                label = "일반 회원";
                break;
        }
        return label;
    }
}
