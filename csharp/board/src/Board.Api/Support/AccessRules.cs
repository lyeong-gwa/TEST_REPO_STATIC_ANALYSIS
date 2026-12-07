using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>게시글/댓글/첨부 접근 권한과 화면 표기 규칙.</summary>
public static class AccessRules
{
    /// <summary>글 머리 배지 문구.</summary>
    public static string PostBadge(bool notice)
    {
        // [BadCode][STY-26] 두 분기가 return 만 수행하는 if-else
        if (notice)
        {
            return "공지";
        }
        else
        {
            return "일반";
        }
    }

    /// <summary>댓글 종류 표기.</summary>
    public static string CommentLabel(long? parentId)
    {
        string label;
        // [BadCode][STY-26] 두 분기가 같은 변수에 대입만 하는 if-else
        if (parentId.HasValue)
        {
            label = "답글";
        }
        else
        {
            label = "댓글";
        }
        return label;
    }

    /// <summary>첨부 크기 구분.</summary>
    public static string SizeClass(long sizeBytes)
    {
        // [BadCode][STY-26] 두 분기가 return 만 수행하는 if-else
        if (sizeBytes > 1048576)
        {
            return "대용량";
        }
        else
        {
            return "일반";
        }
    }

    /// <summary>작성자 본인만 글을 고칠 수 있다.</summary>
    public static bool CanEditPost(Member? viewer, Post post)
    {
        // [BadCode][CTL-06] 합칠 수 있는 중첩 if
        if (viewer != null)
        {
            if (viewer.Id == post.AuthorId)
            {
                return true;
            }
        }
        return false;
    }

    /// <summary>작성자 본인만 댓글을 지울 수 있다.</summary>
    public static bool CanDeleteComment(Member? viewer, Comment comment)
    {
        // [BadCode][CTL-06] 합칠 수 있는 중첩 if
        if (viewer != null)
        {
            if (viewer.Id == comment.AuthorId)
            {
                return true;
            }
        }
        return false;
    }

    /// <summary>공개된 글만 열람 횟수를 올린다.</summary>
    public static int CountedViews(Post post, int views)
    {
        // [BadCode][CTL-06] 합칠 수 있는 중첩 if
        if (post.IsVisible)
        {
            if (views > 0)
            {
                return views;
            }
        }
        return 0;
    }

    /// <summary>재고(남은 첨부 슬롯)가 있는지 확인한다.</summary>
    public static bool HasSlot(int[] slots, int index)
    {
        // [BadCode][STY-07] & 로 범위를 검사한 뒤에도 배열 접근이 평가됨
        return index < slots.Length & slots[index] > 0;
    }

    /// <summary>해시 태그로 시작하는 검색어인지 확인한다.</summary>
    public static bool IsTagKeyword(string keyword)
    {
        // [BadCode][STY-07] & 로 길이를 검사한 뒤에도 keyword[0] 이 평가됨
        return keyword.Length > 0 & keyword[0] == '#';
    }

    /// <summary>목록의 해당 위치에 태그가 있는지 확인한다.</summary>
    public static bool HasTagAt(List<string> tags, int index)
    {
        // [BadCode][STY-07] & 로 범위를 검사한 뒤에도 tags[index] 가 평가됨
        return index < tags.Count & tags[index].Length > 0;
    }

    /// <summary>글 작성 권한.</summary>
    public static bool CanWrite(bool loggedIn, bool banned)
    {
        // [BadCode][STY-27] banned == true 는 banned 로 단순화 가능
        if (banned == true)
        {
            return false;
        }
        return loggedIn;
    }

    /// <summary>댓글 수정 권한.</summary>
    public static bool CanEditComment(bool writer)
    {
        // [BadCode][STY-27] 조건 ? true : false 는 조건으로 단순화 가능
        return writer ? true : false;
    }

    /// <summary>비공개 글 여부.</summary>
    public static bool IsHidden(Post post)
    {
        // [BadCode][STY-27] post.IsVisible == false 는 부정으로 단순화 가능
        return post.IsVisible == false;
    }

    /// <summary>공개 글 수를 센다.</summary>
    public static int VisibleCount(IEnumerable<Post> posts)
    {
        int visible = posts.Count(p => p.IsVisible);
        // [BadCode][BLK-04] 효과가 없는 if 문
        if (visible > 1000)
        {
            ;
        }
        return visible;
    }

    /// <summary>삭제되지 않은 댓글 수를 센다.</summary>
    public static int LiveCommentCount(IEnumerable<Comment> comments)
    {
        int live = comments.Count(c => !c.Deleted);
        return live;
    }
}
