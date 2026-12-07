namespace Board.Api.Support;

/// <summary>게시글·댓글·닉네임 등록 전에 금칙어, 차단 IP, 예약어를 확인한다.</summary>
public sealed class BannedWordFilter
{
    public bool IsBannedWord(string word)
    {
        // [GoodCode][COL-05] 금칙어를 채운 목록을 조회
        List<string> banned = new List<string> { "광고", "도박" };
        return banned.Contains(word);
    }

    public bool IsBlockedAddress(string address)
    {
        // [GoodCode][COL-05] 차단 IP 를 채운 목록을 조회
        List<string> blocked = new List<string> { "10.0.0.99", "10.0.0.100" };
        return blocked.Contains(address);
    }

    public bool IsReservedNickname(string nickname)
    {
        // [GoodCode][COL-05] 예약 닉네임을 채운 목록을 조회
        List<string> reserved = new List<string> { "admin", "운영자" };
        return reserved.Contains(nickname);
    }
}
