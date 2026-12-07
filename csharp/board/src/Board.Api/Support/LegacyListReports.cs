using System.Collections;
using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>구 모듈이 넘기는 목록(ArrayList 포함)을 집계하는 리포트 도우미.</summary>
public sealed class LegacyListReports
{
    public bool AllSizesValid(List<int> sizes, int limit)
    {
        bool valid = true;
        // [BadCode][COL-21] 모든 요소 검사를 foreach 로 직접 구현
        foreach (int size in sizes)
        {
            if (size > limit)
            {
                valid = false;
                break;
            }
        }
        return valid;
    }

    public bool AllTitlesFilled(string[] titles)
    {
        bool filled = true;
        // [BadCode][COL-21] 모든 요소 검사를 foreach 로 직접 구현
        foreach (string title in titles)
        {
            if (title.Length == 0)
            {
                filled = false;
                break;
            }
        }
        return filled;
    }

    public bool AllVisible(List<Post> posts)
    {
        bool visible = true;
        // [BadCode][COL-21] 모든 요소 검사를 foreach 로 직접 구현
        foreach (Post post in posts)
        {
            if (!post.IsVisible)
            {
                visible = false;
                break;
            }
        }
        return visible;
    }

    public int TotalNameLength(ArrayList names)
    {
        int total = 0;
        // [BadCode][COL-22] foreach 첫 줄에서 반복 변수를 string 으로 캐스팅
        foreach (object item in names)
        {
            string name = (string)item;
            total += name.Trim().Length;
        }
        return total;
    }

    public int TotalSizes(ArrayList sizes)
    {
        int total = 0;
        // [BadCode][COL-22] foreach 첫 줄에서 반복 변수를 int 로 캐스팅
        foreach (object item in sizes)
        {
            int size = (int)item;
            total += size;
        }
        return total;
    }

    public int TotalLikes(ArrayList posts)
    {
        int total = 0;
        // [BadCode][COL-22] foreach 첫 줄에서 반복 변수를 Post 로 캐스팅
        foreach (object item in posts)
        {
            Post post = (Post)item;
            total += post.LikeCount;
        }
        return total;
    }

    public Member? FindMember(List<Member> members, string loginId)
    {
        // [BadCode][COL-23] 조건에 맞는 첫 요소 검색을 foreach 로 직접 구현
        foreach (Member member in members)
        {
            if (member.LoginId == loginId)
            {
                return member;
            }
        }
        return null;
    }

    public Post? FindPost(List<Post> posts, long id)
    {
        // [BadCode][COL-23] 조건에 맞는 첫 요소 검색을 foreach 로 직접 구현
        foreach (Post post in posts)
        {
            if (post.Id == id)
            {
                return post;
            }
        }
        return null;
    }

    public Category? FindCategory(List<Category> categories, string code)
    {
        // [BadCode][COL-23] 조건에 맞는 첫 요소 검색을 foreach 로 직접 구현
        foreach (Category category in categories)
        {
            if (category.Code == code)
            {
                return category;
            }
        }
        return null;
    }

    public List<string> Titles(ArrayList items)
    {
        var titles = new List<string>();
        // [BadCode][COL-24] foreach 첫 줄에서 as 로 타입을 걸러냄
        foreach (object item in items)
        {
            string? title = item as string;
            if (title != null)
            {
                titles.Add(title);
            }
        }
        return titles;
    }

    public List<long> Ids(ArrayList items)
    {
        var ids = new List<long>();
        // [BadCode][COL-24] foreach 첫 줄에서 as 로 타입을 걸러냄
        foreach (object item in items)
        {
            Post? post = item as Post;
            if (post != null)
            {
                ids.Add(post.Id);
            }
        }
        return ids;
    }

    public List<string> Names(ArrayList items)
    {
        var names = new List<string>();
        // [BadCode][COL-24] foreach 첫 줄에서 as 로 타입을 걸러냄
        foreach (object item in items)
        {
            Member? member = item as Member;
            if (member != null)
            {
                names.Add(member.Nickname);
            }
        }
        return names;
    }

    public long TotalBytes(List<Attachment> attachments)
    {
        long total = 0;
        // [BadCode][COL-25] foreach 첫 줄에서 반복 변수를 다른 값으로 변환
        foreach (Attachment attachment in attachments)
        {
            long bytes = attachment.SizeBytes;
            total += bytes;
        }
        return total;
    }

    public int TotalContentLength(List<Comment> comments)
    {
        int total = 0;
        // [BadCode][COL-25] foreach 첫 줄에서 반복 변수를 다른 값으로 변환
        foreach (Comment comment in comments)
        {
            string text = comment.Content.Trim();
            total += text.Length;
        }
        return total;
    }

    public int TotalTitleLength(List<Post> posts)
    {
        int total = 0;
        // [BadCode][COL-25] foreach 첫 줄에서 반복 변수를 다른 값으로 변환
        foreach (Post post in posts)
        {
            int length = post.Title.Length;
            total += length;
        }
        return total;
    }
}
