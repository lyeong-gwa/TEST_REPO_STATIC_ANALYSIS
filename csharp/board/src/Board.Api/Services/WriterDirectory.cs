using Board.Api.Domain;

namespace Board.Api.Services;

/// <summary>작성자 키로 닉네임을 찾는 메모리 디렉터리와 오늘 본 작성자 집합.</summary>
public sealed class WriterDirectory
{
    private readonly Dictionary<WriterKey, string> _nicknames = new();
    private readonly HashSet<WriterKey> _seen = new();

    public void Register(WriterKey key, string nickname)
    {
        // [GoodCode][OOP-19] GetHashCode 를 함께 재정의한 WriterKey 사용
        _nicknames.Add(key, nickname);
    }

    public bool IsRegistered(WriterKey key)
    {
        // [GoodCode][OOP-19] GetHashCode 를 함께 재정의한 WriterKey 사용
        return _nicknames.ContainsKey(key);
    }

    public bool MarkSeen(WriterKey key)
    {
        // [GoodCode][OOP-19] GetHashCode 를 함께 재정의한 WriterKey 사용
        return _seen.Add(key);
    }
}
