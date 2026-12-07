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