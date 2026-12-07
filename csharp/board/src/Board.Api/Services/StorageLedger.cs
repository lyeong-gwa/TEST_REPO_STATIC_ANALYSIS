namespace Board.Api.Services;

/// <summary>게시글·첨부·댓글·회원·조회·추천 집계를 서로 맞물려 갱신하는 원장.</summary>
public static class StorageLedger
{
    // [BadCode][CON-16] AttachmentLock 과 PostLock 을 메서드마다 반대 순서로 중첩 잠금
    private static readonly object AttachmentLock = new();
    private static readonly object PostLock = new();
    // [BadCode][CON-16] CommentLock 과 MemberLock 을 메서드마다 반대 순서로 중첩 잠금
    private static readonly object CommentLock = new();
    private static readonly object MemberLock = new();
    // [BadCode][CON-16] LikeLock 과 ViewLock 을 메서드마다 반대 순서로 중첩 잠금
    private static readonly object LikeLock = new();
    private static readonly object ViewLock = new();

    private static int _attachments;
    private static int _posts;
    private static int _comments;
    private static int _members;
    private static int _likes;
    private static int _views;

    public static void AttachToPost()
    {
        lock (PostLock)
        {
            lock (AttachmentLock)
            {
                _posts++;
                _attachments++;
            }
        }
    }

    public static void DetachFromPost()
    {
        lock (AttachmentLock)
        {
            lock (PostLock)
            {
                _posts--;
                _attachments--;
            }
        }
    }

    public static void CommentByMember()
    {
        lock (MemberLock)
        {
            lock (CommentLock)
            {
                _members++;
                _comments++;
            }
        }
    }

    public static void RemoveMemberComment()
    {
        lock (CommentLock)
        {
            lock (MemberLock)
            {
                _members--;
                _comments--;
            }
        }
    }

    public static void ViewAndLike()
    {
        lock (ViewLock)
        {
            lock (LikeLock)
            {
                _views++;
                _likes++;
            }
        }
    }

    public static void CancelViewAndLike()
    {
        lock (LikeLock)
        {
            lock (ViewLock)
            {
                _views--;
                _likes--;
            }
        }
    }

    public static int Snapshot()
    {
        return _attachments + _posts + _comments + _members + _likes + _views;
    }
}
