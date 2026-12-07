using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>게시글/댓글/첨부 접근 권한과 화면 표기 규칙.</summary>
public static class AccessRules
{
    /// <summary>글 머리 배지 문구.</summary>
    public static string PostBadge(bool notice)
    {
        // [GoodCode][STY-26] 삼항 연산자로 표현
        return notice ? "공지" : "일반";
    }

    /// <summary>댓글 종류 표기.</summary>
    public static string CommentLabel(long? parentId)
    {
        string label;
        // [GoodCode][STY-26] 삼항 연산자로 대입
        label = parentId.HasValue ? "답글" : "댓글";
        return label;
    }

    /// <summary>첨부 크기 구분.</summary>
    public static string SizeClass(long sizeBytes)
    {
        // [GoodCode][STY-26] 삼항 연산자로 표현
        return sizeBytes > 1048576 ? "대용량" : "일반";
    }

    /// <summary>작성자 본인만 글을 고칠 수 있다.</summary>
    public static bool CanEditPost(Member? viewer, Post post)
    {
        // [GoodCode][CTL-06] 두 조건을 && 로 결합
        if (viewer != null && viewer.Id == post.AuthorId)
        {
            return true;
        }
        return false;
    }

    /// <summary>작성자 본인만 댓글을 지울 수 있다.</summary>
    public static bool CanDeleteComment(Member? viewer, Comment comment)
    {
        // [GoodCode][CTL-06] 두 조건을 && 로 결합
        if (viewer != null && viewer.Id == comment.AuthorId)
        {
            return true;
        }
        return false;
    }

    /// <summary>공개된 글만 열람 횟수를 올린다.</summary>
    public static int CountedViews(Post post, int views)
    {
        // [GoodCode][CTL-06] 두 조건을 && 로 결합
        if (post.IsVisible && views > 0)
        {
            return views;
        }
        return 0;
    }

    /// <summary>재고(남은 첨부 슬롯)가 있는지 확인한다.</summary>
    public static bool HasSlot(int[] slots, int index)
    {
        // [GoodCode][STY-07] && 로 단락 평가
        return index < slots.Length && slots[index] > 0;
    }

    /// <summary>해시 태그로 시작하는 검색어인지 확인한다.</summary>
    public static bool IsTagKeyword(string keyword)
    {
        // [GoodCode][STY-07] && 로 단락 평가
        return keyword.Length > 0 && keyword[0] == '#';
    }

    /// <summary>목록의 해당 위치에 태그가 있는지 확인한다.</summary>
    public static bool HasTagAt(List<string> tags, int index)
    {
        // [GoodCode][STY-07] && 로 단락 평가
        return index < tags.Count && tags[index].Length > 0;
    }

    /// <summary>글 작성 권한.</summary>
    public static bool CanWrite(bool loggedIn, bool banned)
    {
        // [GoodCode][STY-27] 변수를 직접 조건으로 사용
        if (banned)
        {
            return false;
        }
        return loggedIn;
    }

    /// <summary>댓글 수정 권한.</summary>
    public static bool CanEditComment(bool writer)
    {
        // [GoodCode][STY-27] 불리언 값을 그대로 반환
        return writer;
    }

    /// <summary>비공개 글 여부.</summary>
    public static bool IsHidden(Post post)
    {
        // [GoodCode][STY-27] 부정 연산자 사용
        return !post.IsVisible;
    }

    /// <summary>공개 글 수를 센다.</summary>
    public static int VisibleCount(IEnumerable<Post> posts)
    {
        int visible = posts.Count(p => p.IsVisible);
        // [GoodCode][BLK-04] 효과가 없는 if 문을 제거
        return visible;
    }

    /// <summary>삭제되지 않은 댓글 수를 센다.</summary>
    public static int LiveCommentCount(IEnumerable<Comment> comments)
    {
        int live = comments.Count(c => !c.Deleted);
        return live;
    }
}
