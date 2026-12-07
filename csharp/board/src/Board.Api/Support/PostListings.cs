using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>게시글/댓글 목록 화면에서 쓰는 필터와 요약 도우미.</summary>
public static class PostListings
{
    /// <summary>공지로 지정된 글만 모은다.</summary>
    public static List<Post> Notices(IEnumerable<Post> posts)
    {
        var notices = new List<Post>();
        // [BadCode][COL-26] if 하나로 걸러내는 foreach
        foreach (Post post in posts)
        {
            if (post.Notice)
            {
                notices.Add(post);
            }
        }
        return notices;
    }

    /// <summary>삭제되지 않은 댓글 본문만 모은다.</summary>
    public static List<string> VisibleComments(IEnumerable<Comment> comments)
    {
        var lines = new List<string>();
        // [BadCode][COL-26] if 하나로 걸러내는 foreach
        foreach (Comment comment in comments)
        {
            if (!comment.Deleted)
            {
                lines.Add(comment.Content);
            }
        }
        return lines;
    }

    /// <summary>제목 목록을 복사한다.</summary>
    public static List<string> TitleList(IEnumerable<string> titles)
    {
        // [BadCode][COL-27] 요소를 그대로 돌려주는 불필요한 Select
        return titles.Select(t => t).ToList();
    }

    /// <summary>글 번호 목록을 복사한다.</summary>
    public static List<long> IdList(IEnumerable<long> ids)
    {
        // [BadCode][COL-27] 요소를 그대로 돌려주는 불필요한 Select
        return ids.Select(id => id).ToList();
    }

    /// <summary>태그 배열을 복사한다.</summary>
    public static string[] TagArray(IEnumerable<string> tags)
    {
        // [BadCode][COL-27] 요소를 그대로 돌려주는 불필요한 Select
        return tags.Select(tag => tag).ToArray();
    }

    /// <summary>글이 하나도 없는지 확인한다.</summary>
    public static bool HasNoPosts(List<Post> posts)
    {
        // [BadCode][COL-16] 목록 크기는 음수가 될 수 없어 항상 false
        return posts.Count < 0;
    }

    /// <summary>페이지에 글이 하나라도 있는지 확인한다.</summary>
    public static bool HasAnyPost(Post[] page)
    {
        // [BadCode][COL-16] 배열 길이는 항상 0 이상이라 항상 true
        return page.Length >= 0;
    }

    /// <summary>댓글에 답글이 달렸는지 확인한다.</summary>
    public static bool HasReplies(ICollection<Comment> replies)
    {
        // [BadCode][COL-16] 컬렉션 크기는 항상 0 이상이라 항상 true
        return replies.Count >= 0;
    }
}
