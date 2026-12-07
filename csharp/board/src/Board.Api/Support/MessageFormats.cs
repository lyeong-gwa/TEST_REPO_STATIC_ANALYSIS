namespace Board.Api.Support;

/// <summary>알림·메일에 쓰는 문구 조립.</summary>
public sealed class MessageFormats
{
    public string PaymentLine(int amount, int orderNo)
    {
        // [BadCode][STR-23] orderNo 인자가 형식 문자열에서 사용되지 않음
        return string.Format("결제금액 {0}", amount, orderNo);
    }

    public string CommentLine(string nickname, long postId, string title)
    {
        // [BadCode][STR-23] title 인자가 형식 문자열에서 사용되지 않음
        return string.Format("{0}님이 {1}번 글에 댓글을 남겼습니다.", nickname, postId, title);
    }

    public string NoticeLine(string title, DateTime at, string author)
    {
        // [BadCode][STR-23] author 인자가 형식 문자열에서 사용되지 않음
        return string.Format("[공지] {0} ({1:yyyy-MM-dd})", title, at, author);
    }
}
