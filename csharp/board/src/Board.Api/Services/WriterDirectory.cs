using Board.Api.Domain;

namespace Board.Api.Services;

/// <summary>작성자 키로 닉네임을 찾는 메모리 디렉터리와 오늘 본 작성자 집합.</summary>
public sealed class WriterDirectory
{
    private readonly Dictionary<WriterKey, string> _nicknames = new();
    private readonly HashSet<WriterKey> _seen = new();

    public void Register(WriterKey key, string nickname)
    {
        // [BadCode][OOP-19] Equals 만 재정의한 WriterKey 를 해시 키로 사용
        _nicknames.Add(key, nickname);
    }

    public bool IsRegistered(WriterKey key)
    {
        // [BadCode][OOP-19] Equals 만 재정의한 WriterKey 로 ContainsKey 호출
        return _nicknames.ContainsKey(key);
    }

    public bool MarkSeen(WriterKey key)
    {
        // [BadCode][OOP-19] Equals 만 재정의한 WriterKey 를 HashSet 에 추가
        return _seen.Add(key);
    }
}
