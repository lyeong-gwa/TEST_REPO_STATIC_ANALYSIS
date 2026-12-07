using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>회원·게시글·댓글·첨부파일 사이의 소유 관계 확인.</summary>
public sealed class OwnershipChecks
{
    public bool IsAuthor(Member member, Post post)
    {
        // [GoodCode][TYP-04] 회원 ID 와 작성자 ID 를 비교
        return member.Id.Equals(post.AuthorId);
    }

    public bool BelongsToPost(Comment comment, Post post)
    {
        // [GoodCode][TYP-04] 댓글의 게시글 ID 와 게시글 ID 를 비교
        return comment.PostId.Equals(post.Id);
    }

    public bool IsAttachedTo(Attachment attachment, Post post)
    {
        // [GoodCode][TYP-04] 첨부파일의 게시글 ID 와 게시글 ID 를 비교
        return attachment.PostId.Equals(post.Id);
    }
}
