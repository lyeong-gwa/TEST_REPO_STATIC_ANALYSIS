using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>게시글/댓글 목록 화면에서 쓰는 필터와 요약 도우미.</summary>
public static class PostListings
{
    /// <summary>공지로 지정된 글만 모은다.</summary>
    public static List<Post> Notices(IEnumerable<Post> posts)
    {
        var notices = new List<Post>();
        // [GoodCode][COL-26] Where 로 공지 글만 순회
        foreach (Post post in posts.Where(p => p.Notice))
        {
            notices.Add(post);
        }
        return notices;
    }

    /// <summary>삭제되지 않은 댓글 본문만 모은다.</summary>
    public static List<string> VisibleComments(IEnumerable<Comment> comments)
    {
        var lines = new List<string>();
        // [GoodCode][COL-26] Where 로 삭제되지 않은 댓글만 순회
        foreach (Comment comment in comments.Where(c => !c.Deleted))
        {
            lines.Add(comment.Content);
        }
        return lines;
    }

    /// <summary>제목 목록을 복사한다.</summary>
    public static List<string> TitleList(IEnumerable<string> titles)
    {
        // [GoodCode][COL-27] Select 없이 ToList 만 호출
        return titles.ToList();
    }

    /// <summary>글 번호 목록을 복사한다.</summary>
    public static List<long> IdList(IEnumerable<long> ids)
    {
        // [GoodCode][COL-27] Select 없이 ToList 만 호출
        return ids.ToList();
    }

    /// <summary>태그 배열을 복사한다.</summary>
    public static string[] TagArray(IEnumerable<string> tags)
    {
        // [GoodCode][COL-27] Select 없이 ToArray 만 호출
        return tags.ToArray();
    }

    /// <summary>글이 하나도 없는지 확인한다.</summary>
    public static bool HasNoPosts(List<Post> posts)
    {
        // [GoodCode][COL-16] 비어 있는지는 0 과 같은지 비교
        return posts.Count == 0;
    }

    /// <summary>페이지에 글이 하나라도 있는지 확인한다.</summary>
    public static bool HasAnyPost(Post[] page)
    {
        // [GoodCode][COL-16] 하나라도 있는지는 0 보다 큰지 비교
        return page.Length > 0;
    }

    /// <summary>댓글에 답글이 달렸는지 확인한다.</summary>
    public static bool HasReplies(ICollection<Comment> replies)
    {
        // [GoodCode][COL-16] 답글이 있는지는 0 보다 큰지 비교
        return replies.Count > 0;
    }
}
