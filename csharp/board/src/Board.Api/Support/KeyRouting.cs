using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>키 비교와 저장소 분배(샤딩) 규칙.</summary>
public static class KeyRouting
{
    /// <summary>작성자 객체가 비어 있는지 확인한다.</summary>
    public static bool IsEmptyWriter(long id)
    {
        Member target = new Member { Id = id };
        // [BadCode][NUL-01] Equals(null) 은 항상 false
        return target.Equals(null);
    }

    /// <summary>글 객체가 비어 있는지 확인한다.</summary>
    public static bool IsEmptyPost(long id)
    {
        Post target = new Post { Id = id };
        // [BadCode][NUL-01] Equals(null) 은 항상 false
        return target.Equals(null);
    }

    /// <summary>댓글 객체가 비어 있는지 확인한다.</summary>
    public static bool IsEmptyComment(long id)
    {
        Comment target = new Comment { Id = id };
        // [BadCode][NUL-01] Equals(null) 은 항상 false
        return target.Equals(null);
    }

    /// <summary>작성자가 같은지 비교한다.</summary>
    public static bool SameAuthor(long writerId, long loginId)
    {
        // [BadCode][TYP-24] 값 타입에 ReferenceEquals 사용(박싱되어 항상 false)
        return object.ReferenceEquals(writerId, loginId);
    }

    /// <summary>같은 날 작성되었는지 비교한다.</summary>
    public static bool SameDay(DateTime first, DateTime second)
    {
        // [BadCode][TYP-24] 값 타입에 ReferenceEquals 사용(박싱되어 항상 false)
        return object.ReferenceEquals(first.Date, second.Date);
    }

    /// <summary>게시 상태가 같은지 비교한다.</summary>
    public static bool SameStatus(PostStatus first, PostStatus second)
    {
        // [BadCode][TYP-24] 값 타입에 ReferenceEquals 사용(박싱되어 항상 false)
        return object.ReferenceEquals(first, second);
    }

    /// <summary>글이 저장될 샤드 번호.</summary>
    public static int PostShard(int postId, int shards)
    {
        // [BadCode][API-28] int 의 GetHashCode() 는 값 그대로라 호출이 불필요
        return postId.GetHashCode() % shards;
    }

    /// <summary>댓글이 저장될 샤드 번호.</summary>
    public static int CommentShard(int commentId, int shards)
    {
        // [BadCode][API-28] int 의 GetHashCode() 는 값 그대로라 호출이 불필요
        return commentId.GetHashCode() % shards;
    }

    /// <summary>알림이 쌓일 버킷 번호.</summary>
    public static int NoticeBucket(int memberId, int buckets)
    {
        // [BadCode][API-28] int 의 GetHashCode() 는 값 그대로라 호출이 불필요
        return memberId.GetHashCode() % buckets;
    }
}
