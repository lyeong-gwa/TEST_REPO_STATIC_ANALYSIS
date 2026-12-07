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