namespace Board.Api.Services;

/// <summary>게시글·첨부·댓글·회원·조회·추천 집계를 서로 맞물려 갱신하는 원장.</summary>
public static class StorageLedger
{
    // [GoodCode][CON-16] 항상 PostLock -> AttachmentLock 순서로 잠금
    private static readonly object AttachmentLock = new();
    private static readonly object PostLock = new();
    // [GoodCode][CON-16] 항상 MemberLock -> CommentLock 순서로 잠금
    private static readonly object CommentLock = new();
    private static readonly object MemberLock = new();
    // [GoodCode][CON-16] 항상 ViewLock -> LikeLock 순서로 잠금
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
        lock (PostLock)
        {
            lock (AttachmentLock)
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
        lock (MemberLock)
        {
            lock (CommentLock)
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
        lock (ViewLock)
        {
            lock (LikeLock)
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
