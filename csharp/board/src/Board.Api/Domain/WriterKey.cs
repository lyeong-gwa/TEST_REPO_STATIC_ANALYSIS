namespace Board.Api.Domain;

/// <summary>작성자를 로그인 ID 로 구분하는 해시 키.</summary>
public sealed class WriterKey
{
    public WriterKey(string loginId)
    {
        LoginId = loginId;
    }

    public string LoginId { get; }

    public override bool Equals(object? obj)
    {
        return obj is WriterKey other && other.LoginId == LoginId;
    }

    public override int GetHashCode()
    {
        return LoginId.GetHashCode();
    }
}
