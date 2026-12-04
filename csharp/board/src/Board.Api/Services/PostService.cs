using Board.Api.Domain;
using Board.Api.Repositories;
using Board.Api.Support;
using Board.Api.Web.Dtos;

namespace Board.Api.Services;

/// <summary>게시글 목록/조회/작성/수정/삭제/좋아요.</summary>
public sealed class PostService
{
    // [GoodCode][BLK-14] 제목 길이 검증에서 사용하는 private 필드
    private static readonly int MaxTitleLength = 200;
    private static readonly int MaxContentLength = 20000;

    private readonly PostRepository _posts;
    private readonly CategoryService _categories;
    private readonly MemberService _members;
    private readonly ViewCountBuffer _views;
    private readonly NotificationService _notifications;
    private readonly AuditService _audit;
    private readonly TimeProvider _time;

    public PostService(
        PostRepository posts,
        CategoryService categories,
        MemberService members,
        ViewCountBuffer views,
        NotificationService notifications,
        AuditService audit,
        TimeProvider time)
    {
        _posts = posts;
        _categories = categories;
        _members = members;
        _views = views;
        _notifications = notifications;
        _audit = audit;
        _time = time;
    }

    public PageResponse<PostSummaryResponse> List(string? categoryCode, PageQuery page)
    {
        long? categoryId = null;
        if (!string.IsNullOrEmpty(categoryCode))
        {
            categoryId = _categories.GetByCode(categoryCode).Id;
        }
        List<Post> posts = _posts.FindPublished(categoryId, page.Offset, page.Size);
        long total = _posts.CountPublished(categoryId);
        var items = new List<PostSummaryResponse>();
        foreach (Post post in posts)
        {
            items.Add(PostSummaryResponse.From(post));
        }
        return new PageResponse<PostSummaryResponse>(items, page.Page, page.Size, total, page.TotalPages(total));
    }

    /// <summary>게시글 조회. countView 이면 조회수 버퍼에 1을 더한다 (DB 반영은 주기적으로).</summary>
    public Post Get(long id, bool countView)
    {
        Post? post = _posts.FindById(id);
        if (post == null || !post.IsVisible)
        {
            throw new NotFoundException("게시글을 찾을 수 없습니다.");
        }
        if (countView)
        {
            _views.Increment(id);
            post.ViewCount += _views.Pending(id);
        }
        return post;
    }

    public Post Create(long? memberId, PostCreateRequest request)
    {
        Member author = _members.RequireActive(memberId);
        Category category = _categories.RequireWritable(request.CategoryCode, author);
        Validate(request.Title, request.Content);
        // [GoodCode][BLK-04] 일반 회원의 공지 지정은 거부
        if (request.Notice && !author.IsAdmin)
        {
            throw new ForbiddenException("공지 지정은 관리자만 할 수 있습니다.");
        }
        DateTime now = Now();
        var post = new Post
        {
            CategoryId = category.Id,
            AuthorId = author.Id,
            Title = NormalizeTitle(request.Title!),
            Content = request.Content!,
            Status = PostStatus.Published,
            Notice = request.Notice,
            Tags = JoinTags(request.Tags),
            CreatedAt = now,
            UpdatedAt = now,
        };
        post.Id = _posts.Insert(post);
        _audit.Record(author.Id, "POST_CREATE", "post:" + post.Id, null);
        if (post.Notice)
        {
            _notifications.Notify(author.Id, NotificationType.Notice, post.Title, now);
        }
        return post;
    }

    public Post Update(long? memberId, long id, PostUpdateRequest request)
    {
        Member member = _members.RequireActive(memberId);
        Post post = Get(id, false);
        RequireOwnerOrAdmin(member, post);
        Validate(request.Title, request.Content);
        post.Title = NormalizeTitle(request.Title!);
        post.Content = request.Content!;
        post.Tags = JoinTags(request.Tags);
        post.UpdatedAt = Now();
        _posts.Update(post);
        _audit.Record(member.Id, "POST_UPDATE", "post:" + post.Id, null);
        return post;
    }

    public void Delete(long? memberId, long id)
    {
        Member member = _members.RequireActive(memberId);
        Post post = Get(id, false);
        RequireOwnerOrAdmin(member, post);
        _posts.UpdateStatus(post.Id, PostStatus.Deleted, Now());
        _audit.Record(member.Id, "POST_DELETE", "post:" + post.Id, null);
    }

    /// <summary>좋아요. 이미 눌렀으면 그대로 두고 현재 좋아요 수를 돌려준다.</summary>
    public int Like(long? memberId, long id)
    {
        Member member = _members.RequireActive(memberId);
        Post post = Get(id, false);
        bool added = _posts.AddLike(post.Id, member.Id);
        if (added && post.AuthorId != member.Id)
        {
            _notifications.Notify(post.AuthorId, NotificationType.Like, post.Title, Now());
        }
        return added ? post.LikeCount + 1 : post.LikeCount;
    }

    private static void RequireOwnerOrAdmin(Member member, Post post)
    {
        if (post.AuthorId != member.Id && !member.IsAdmin)
        {
            throw new ForbiddenException("작성자 또는 관리자만 할 수 있습니다.");
        }
    }

    private static void Validate(string? title, string? content)
    {
        if (string.IsNullOrWhiteSpace(title) || title.Length > 200)
        {
            throw new InvalidInputException("제목은 1~200자로 입력하세요.");
        }
        if (string.IsNullOrWhiteSpace(content) || content.Length > MaxContentLength)
        {
            throw new InvalidInputException("본문은 1~20000자로 입력하세요.");
        }
    }

    private static string? JoinTags(string? raw)
    {
        List<string> tags = TextUtils.SplitTags(raw);
        return tags.Count == 0 ? null : string.Join(",", tags);
    }

    // [BadCode][BLK-12] 호출하는 곳이 없는 private 메서드 (Create/Update 가 직접 정규화)
    private static string NormalizeTitle(string title)
    {
        return TextUtils.NormalizeWhitespace(title);
    }

    private DateTime Now()
    {
        return _time.GetUtcNow().UtcDateTime;
    }
}
