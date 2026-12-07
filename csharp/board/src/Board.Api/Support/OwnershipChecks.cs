using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>회원·게시글·댓글·첨부파일 사이의 소유 관계 확인.</summary>
public sealed class OwnershipChecks
{
    public bool IsAuthor(Member member, Post post)
    {
        // [BadCode][TYP-04] 서로 관련 없는 Member 와 Post 를 Equals 로 비교
        return member.Equals(post);
    }

    public bool BelongsToPost(Comment comment, Post post)
    {
        // [BadCode][TYP-04] 서로 관련 없는 Comment 와 Post 를 Equals 로 비교
        return comment.Equals(post);
    }

    public bool IsAttachedTo(Attachment attachment, Post post)
    {
        // [BadCode][TYP-04] 서로 관련 없는 Attachment 와 Post 를 Equals 로 비교
        return attachment.Equals(post);
    }
}
