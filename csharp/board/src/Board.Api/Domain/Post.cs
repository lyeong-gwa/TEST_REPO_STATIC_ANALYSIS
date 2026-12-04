namespace Board.Api.Domain;

/// <summary>게시글.</summary>
public class Post
{
    public long Id { get; set; }

    public long CategoryId { get; set; }

    public long AuthorId { get; set; }

    public string Title { get; set; } = "";

    public string Content { get; set; } = "";

    public PostStatus Status { get; set; } = PostStatus.Published;

    public int ViewCount { get; set; }

    public int LikeCount { get; set; }

    public bool Notice { get; set; }

    public string? Tags { get; set; }

    public DateTime CreatedAt { get; set; }

    public DateTime UpdatedAt { get; set; }

    public bool IsVisible => Status == PostStatus.Published;
}

/// <summary>게시글 상태. DB 에는 한 글자 코드로 저장한다.</summary>
public enum PostStatus
{
    Draft,
    Published,
    Hidden,
    Deleted,
}

/// <summary>PostStatus 와 DB 코드(T/P/H/D) 변환.</summary>
public static class PostStatusCodes
{
    public static string ToCode(PostStatus status)
    {
        // [BadCode][CTL-23] break 없이 return 으로만 빠져나가는 switch
        switch (status)
        {
            case PostStatus.Draft:
                return "T";
            case PostStatus.Hidden:
                return "H";
            case PostStatus.Deleted:
                return "D";
            default:
                return "P";
        }
    }

    public static PostStatus FromCode(string code)
    {
        PostStatus status;
        switch (code)
        {
            case "T":
                status = PostStatus.Draft;
                break;
            case "H":
                status = PostStatus.Hidden;
                break;
            case "D":
                status = PostStatus.Deleted;
                break;
            default:
                status = PostStatus.Published;
                break;
        }
        return status;
    }
}
