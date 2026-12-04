using System.Text.RegularExpressions;

namespace Board.Api.Support;

/// <summary>개인정보 형식 검사와 마스킹.</summary>
public static class PrivacyMasker
{
    private static readonly Regex ResidentNoPattern = new Regex(@"^\d{6}-[1-4]\d{6}$", RegexOptions.CultureInvariant);

    public static bool IsValidResidentNo(string? value)
    {
        return value != null && ResidentNoPattern.IsMatch(value);
    }

    /// <summary>생년월일과 성별 자리(앞 8자)만 남기고 가린다.</summary>
    public static string MaskResidentNo(string value)
    {
        if (!IsValidResidentNo(value))
        {
            throw new ArgumentException("주민등록번호 형식이 아닙니다.", nameof(value));
        }
        return value.Substring(0, 8) + "******";
    }

    public static string MaskEmail(string email)
    {
        int at = email.IndexOf('@');
        if (at <= 1)
        {
            return email;
        }
        return email.Substring(0, 1) + new string('*', at - 1) + email.Substring(at);
    }
}
