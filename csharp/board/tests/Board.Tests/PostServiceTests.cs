using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Support;
using Board.Api.Web.Dtos;

namespace Board.Tests;

public sealed class PostServiceTests : IDisposable
{
    private readonly TestBoard _board = new TestBoard();

    public void Dispose()
    {
        _board.Dispose();
    }

    [Fact]
    public void Create_get_and_list()
    {
        Member author = _board.Join("writer");
        Post post = _board.PostService.Create(author.Id, new PostCreateRequest("free", "  첫   글  ", "본문입니다", "C#, Board", false));

        Assert.Equal("첫 글", post.Title);
        Assert.Equal("c#,board", post.Tags);

        Post loaded = _board.PostService.Get(post.Id, true);
        Assert.Equal(1, loaded.ViewCount);

        PageResponse<PostSummaryResponse> page = _board.PostService.List("free", PageQuery.Parse("1", "10"));
        Assert.Equal(1, page.Total);
        Assert.Equal(post.Id, page.Items[0].Id);
    }

    [Fact]
    public void Views_are_flushed_to_database()
    {
        Member author = _board.Join("writer");
        Post post = _board.Write(author, "조회수", "본문");
        _board.PostService.Get(post.Id, true);
        _board.PostService.Get(post.Id, true);

        Assert.Equal(1, _board.Views.Flush());
        Assert.Equal(2, _board.Posts.FindById(post.Id)!.ViewCount);
        Assert.Equal(0, _board.Views.Flush());
    }

    [Fact]
    public void Only_owner_can_update_and_delete()
    {
        Member author = _board.Join("writer");
        Member other = _board.Join("other");
        Post post = _board.Write(author, "제목", "본문");

        Assert.Throws<ForbiddenException>(() => _board.PostService.Update(other.Id, post.Id, new PostUpdateRequest("x", "y", null)));
        Post updated = _board.PostService.Update(author.Id, post.Id, new PostUpdateRequest("새 제목", "새 본문", "tag"));
        Assert.Equal("새 제목", updated.Title);

        _board.PostService.Delete(author.Id, post.Id);
        Assert.Throws<NotFoundException>(() => _board.PostService.Get(post.Id, false));
    }

    [Fact]
    public void Like_once_per_member_and_notifies_author()
    {
        Member author = _board.Join("writer");
        Member fan = _board.Join("fan01");
        Post post = _board.Write(author, "좋아요", "본문");

        Assert.Equal(1, _board.PostService.Like(fan.Id, post.Id));
        Assert.Equal(1, _board.PostService.Like(fan.Id, post.Id));
        Notification notification = Assert.Single(_board.Notifications.Inbox(author.Id));
        Assert.Equal(NotificationType.Like, notification.Type);
    }

    [Fact]
    public void Validation_and_category_rules()
    {
        Member author = _board.Join("writer");
        Assert.Throws<InvalidInputException>(() => _board.Write(author, "", "본문"));
        Assert.Throws<InvalidInputException>(() => _board.Write(author, new string('x', 201), "본문"));
        Assert.Throws<ForbiddenException>(() =>
            _board.PostService.Create(author.Id, new PostCreateRequest("notice", "공지", "본문", null, false)));
        Assert.Throws<ForbiddenException>(() =>
            _board.PostService.Create(null, new PostCreateRequest("free", "제목", "본문", null, false)));
    }
}
