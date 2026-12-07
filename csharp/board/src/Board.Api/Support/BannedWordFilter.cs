namespace Board.Api.Support;

/// <summary>게시글·댓글·닉네임 등록 전에 금칙어, 차단 IP, 예약어를 확인한다.</summary>
public sealed class BannedWordFilter
{
    public bool IsBannedWord(string word)
    {
        // [BadCode][COL-05] 아무 값도 채우지 않은 목록을 조회
        List<string> banned = new List<string>();
        return banned.Contains(word);
    }

    public bool IsBlockedAddress(string address)
    {
        // [BadCode][COL-05] 아무 값도 채우지 않은 목록을 조회
        List<string> blocked = new List<string>();
        return blocked.Contains(address);
    }

    public bool IsReservedNickname(string nickname)
    {
        // [BadCode][COL-05] 아무 값도 채우지 않은 목록을 조회
        List<string> reserved = new List<string>();
        return reserved.Contains(nickname);
    }
}
