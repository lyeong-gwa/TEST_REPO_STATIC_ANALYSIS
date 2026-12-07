namespace Board.Api.Support;

/// <summary>알림·메일에 쓰는 문구 조립.</summary>
public sealed class MessageFormats
{
    public string PaymentLine(int amount, int orderNo)
    {
        // [GoodCode][STR-23] 형식 문자열과 인자 개수를 일치시킴
        return string.Format("결제금액 {0}", amount);
    }

    public string CommentLine(string nickname, long postId, string title)
    {
        // [GoodCode][STR-23] 형식 문자열과 인자 개수를 일치시킴
        return string.Format("{0}님이 {1}번 글에 댓글을 남겼습니다.", nickname, postId);
    }

    public string NoticeLine(string title, DateTime at, string author)
    {
        // [GoodCode][STR-23] 형식 문자열과 인자 개수를 일치시킴
        return string.Format("[공지] {0} ({1:yyyy-MM-dd})", title, at);
    }
}
