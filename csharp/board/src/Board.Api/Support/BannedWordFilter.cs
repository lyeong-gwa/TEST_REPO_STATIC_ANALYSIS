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