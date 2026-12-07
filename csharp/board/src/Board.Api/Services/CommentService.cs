using Board.Api.Domain;
using Board.Api.Repositories;
using Board.Api.Web.Dtos;

namespace Board.Api.Services;

/// <summary>댓글/대댓글.</summary>
public sealed class CommentService
{
    private const int MaxContentLength = 1000;
    private const string DeletedText = "삭제된 댓글입니다.";

    private readonly CommentRepository _comments;
    private readonly PostRepository _posts;
    private readonly MemberService _members;
    private readonly NotificationService _notifications;
    private readonly AuditService _audit;
    private readonly TimeProvider _time;

    public CommentService(
        CommentRepository comments,
        PostRepository posts,
        MemberService members,
        NotificationService notifications,
        AuditService audit,
        TimeProvider time)
    {
        _comments = comments;
        _posts = posts;
        _members = members;
        _notifications = notifications;
        _audit = audit;
        _time = time;
    }

    public Comment Add(long? memberId, long postId, CommentRequest request, string? clientIp)
    {
        Member author = _members.RequireActive(memberId);
        Post? post = _posts.FindById(postId);
        if (post == null || !post.IsVisible)
        {
            throw new NotFoundException("게시글을 찾을 수 없습니다.");
        }
        string content = ValidateContent(request.Content, postId);
        if (request.ParentId != null)
        {
            Comment? parent = _comments.FindById(request.ParentId.Value);
            if (parent == null || parent.PostId != postId || parent.ParentId != null)
            {
                throw new InvalidInputException("답글을 달 수 없는 댓글입니다.");
            }
        }
        DateTime now = _time.GetUtcNow().UtcDateTime;
        var comment = new Comment
        {
            PostId = postId,
            AuthorId = author.Id,
            ParentId = request.ParentId,
            Content = content,
            CreatedAt = now,
        };
        comment.Id = _comments.Insert(comment);
        _audit.Record(author.Id, "COMMENT_ADD", "post:" + postId, clientIp);
        if (post.AuthorId != author.Id)
        {
            NotificationType type = request.ParentId == null ? NotificationType.Comment : NotificationType.Reply;
            _notifications.Notify(post.AuthorId, type, post.Title, now);
        }
        return comment;
    }

    /// <summary>게시글의 댓글. 삭제된 댓글은 내용을 가린다.</summary>
    public List<Comment> List(long postId)
    {
        List<Comment> comments = _comments.FindByPost(postId);
        // [BadCode][COL-26] 삭제된 댓글만 처리하는데 Where 없이 foreach 안에서 거름
        foreach (Comment comment in comments)
        {
            if (comment.Deleted)
            {
                comment.Content = DeletedText;
            }
        }
        return comments;
    }

    public void Delete(long? memberId, long commentId)
    {
        Member member = _members.RequireActive(memberId);
        Comment comment = _comments.FindById(commentId) ?? throw new NotFoundException("댓글을 찾을 수 없습니다.");
        if (comment.AuthorId != member.Id && !member.IsAdmin)
        {
            throw new ForbiddenException("작성자 또는 관리자만 삭제할 수 있습니다.");
        }
        _comments.MarkDeleted(comment.Id);
        _audit.Record(member.Id, "COMMENT_DELETE", "comment:" + comment.Id, null);
    }

    // [BadCode][BLK-13] postId 파라미터를 받기만 하고 사용하지 않음
    private static string ValidateContent(string? content, long postId)
    {
        string text = (content ?? "").Trim();
        if (text.Length == 0 || text.Length > MaxContentLength)
        {
            throw new InvalidInputException("댓글은 1~1000자로 입력하세요.");
        }
        return text;
    }
}
