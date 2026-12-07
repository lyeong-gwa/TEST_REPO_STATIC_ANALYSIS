using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>키 비교와 저장소 분배(샤딩) 규칙.</summary>
public static class KeyRouting
{
    /// <summary>작성자 객체가 비어 있는지 확인한다.</summary>
    public static bool IsEmptyWriter(long id)
    {
        Member target = new Member { Id = id };
        // [GoodCode][NUL-01] == null 로 null 여부 검사
        return target == null;
    }

    /// <summary>글 객체가 비어 있는지 확인한다.</summary>
    public static bool IsEmptyPost(long id)
    {
        Post target = new Post { Id = id };
        // [GoodCode][NUL-01] == null 로 null 여부 검사
        return target == null;
    }

    /// <summary>댓글 객체가 비어 있는지 확인한다.</summary>
    public static bool IsEmptyComment(long id)
    {
        Comment target = new Comment { Id = id };
        // [GoodCode][NUL-01] == null 로 null 여부 검사
        return target == null;
    }

    /// <summary>작성자가 같은지 비교한다.</summary>
    public static bool SameAuthor(long writerId, long loginId)
    {
        // [GoodCode][TYP-24] 값 타입은 == 로 값 비교
        return writerId == loginId;
    }

    /// <summary>같은 날 작성되었는지 비교한다.</summary>
    public static bool SameDay(DateTime first, DateTime second)
    {
        // [GoodCode][TYP-24] 값 타입은 == 로 값 비교
        return first.Date == second.Date;
    }

    /// <summary>게시 상태가 같은지 비교한다.</summary>
    public static bool SameStatus(PostStatus first, PostStatus second)
    {
        // [GoodCode][TYP-24] 값 타입은 == 로 값 비교
        return first == second;
    }

    /// <summary>글이 저장될 샤드 번호.</summary>
    public static int PostShard(int postId, int shards)
    {
        // [GoodCode][API-28] 값을 직접 사용
        return postId % shards;
    }

    /// <summary>댓글이 저장될 샤드 번호.</summary>
    public static int CommentShard(int commentId, int shards)
    {
        // [GoodCode][API-28] 값을 직접 사용
        return commentId % shards;
    }

    /// <summary>알림이 쌓일 버킷 번호.</summary>
    public static int NoticeBucket(int memberId, int buckets)
    {
        // [GoodCode][API-28] 값을 직접 사용
        return memberId % buckets;
    }
}
