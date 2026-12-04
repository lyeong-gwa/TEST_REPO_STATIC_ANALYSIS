using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Web.Dtos;

namespace Board.Tests;

public sealed class CommentServiceTests : IDisposable
{
    private readonly TestBoard _board = new TestBoard();

    public void Dispose()
    {
        _board.Dispose();
    }

    [Fact]
    public void Add_reply_and_delete()
    {
        Member author = _board.Join("writer");
        Member reader = _board.Join("reader");
        Post post = _board.Write(author, "댓글 테스트", "본문");

        Comment comment = _board.CommentService.Add(reader.Id, post.Id, new CommentRequest("  좋은 글입니다 ", null), null);
        Comment reply = _board.CommentService.Add(author.Id, post.Id, new CommentRequest("감사합니다", comment.Id), null);
        Assert.Equal("좋은 글입니다", comment.Content);

        List<Comment> comments = _board.CommentService.List(post.Id);
        Assert.Equal(new[] { comment.Id, reply.Id }, comments.Select(c => c.Id));

        _board.CommentService.Delete(reader.Id, comment.Id);
        Assert.Equal("삭제된 댓글입니다.", _board.CommentService.List(post.Id)[0].Content);

        Notification notification = Assert.Single(_board.Notifications.Inbox(author.Id));
        Assert.Equal("[새 댓글] 댓글 테스트", notification.Message);
    }

    [Fact]
    public void Rejects_invalid_parent_and_content()
    {
        Member author = _board.Join("writer");
        Post first = _board.Write(author, "첫 글", "본문");
        Post second = _board.Write(author, "둘째 글", "본문");
        Comment comment = _board.CommentService.Add(author.Id, first.Id, new CommentRequest("댓글", null), null);

        Assert.Throws<InvalidInputException>(() =>
            _board.CommentService.Add(author.Id, second.Id, new CommentRequest("다른 글의 답글", comment.Id), null));
        Assert.Throws<InvalidInputException>(() =>
            _board.CommentService.Add(author.Id, first.Id, new CommentRequest("   ", null), null));
        Assert.Throws<NotFoundException>(() =>
            _board.CommentService.Add(author.Id, 9999, new CommentRequest("없는 글", null), null));
    }

    [Fact]
    public void Notification_messages()
    {
        Assert.Equal("[새 댓글] 답글 - 제목", NotificationService.BuildMessage(NotificationType.Reply, "제목"));
        Assert.Equal("[새 댓글] 제목", NotificationService.BuildMessage(NotificationType.Comment, "제목"));
        Assert.Equal("[좋아요] 제목", NotificationService.BuildMessage(NotificationType.Like, "제목"));
        Assert.Equal("[공지] 제목", NotificationService.BuildMessage(NotificationType.Notice, "제목"));
    }
}
