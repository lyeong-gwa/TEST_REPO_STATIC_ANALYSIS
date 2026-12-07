namespace Board.Api.Support;

/// <summary>회원 프로필 화면에 쓰는 문자열 가공 도우미.</summary>
public sealed class ProfileFormatter
{
    /// <summary>닉네임 길이. 닉네임이 없으면 0.</summary>
    public int NameLength(string? nickname)
    {
        // [GoodCode][EXC-15] null 여부를 먼저 검사
        if (nickname == null)
        {
            return 0;
        }
        return nickname.Length;
    }

    /// <summary>아바타에 쓰는 이름의 첫 글자.</summary>
    public char Initial(string? name)
    {
        // [GoodCode][EXC-15] null 이거나 빈 문자열인지 먼저 검사
        if (string.IsNullOrEmpty(name))
        {
            return '?';
        }
        return name[0];
    }

    /// <summary>이메일의 도메인 부분.</summary>
    public string DomainOf(string? email)
    {