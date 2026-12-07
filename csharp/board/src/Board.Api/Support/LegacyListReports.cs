using System.Collections;
using Board.Api.Domain;

namespace Board.Api.Support;

/// <summary>구 모듈이 넘기는 목록(ArrayList 포함)을 집계하는 리포트 도우미.</summary>
public sealed class LegacyListReports
{
    public bool AllSizesValid(List<int> sizes, int limit)
    {
        // [GoodCode][COL-21] All 로 모든 요소를 검사
        return sizes.All(size => size <= limit);
    }

    public bool AllTitlesFilled(string[] titles)
    {
        // [GoodCode][COL-21] All 로 모든 요소를 검사
        return titles.All(title => title.Length > 0);
    }

    public bool AllVisible(List<Post> posts)
    {
        // [GoodCode][COL-21] All 로 모든 요소를 검사
        return posts.All(post => post.IsVisible);
    }

    public int TotalNameLength(ArrayList names)
    {
        int total = 0;
        // [GoodCode][COL-22] Cast 로 시퀀스를 먼저 string 으로 변환
        foreach (string name in names.Cast<string>())
        {
            total += name.Trim().Length;
        }
        return total;
    }

    public int TotalSizes(ArrayList sizes)
    {
        int total = 0;
        // [GoodCode][COL-22] Cast 로 시퀀스를 먼저 int 로 변환
        foreach (int size in sizes.Cast<int>())
        {
            total += size;
        }
        return total;
    }

    public int TotalLikes(ArrayList posts)
    {
        int total = 0;
        // [GoodCode][COL-22] Cast 로 시퀀스를 먼저 Post 로 변환
        foreach (Post post in posts.Cast<Post>())
        {
            total += post.LikeCount;
        }
        return total;
    }

    public Member? FindMember(List<Member> members, string loginId)
    {
        // [GoodCode][COL-23] FirstOrDefault 로 첫 요소 검색
        return members.FirstOrDefault(member => member.LoginId == loginId);
    }

    public Post? FindPost(List<Post> posts, long id)
    {
        // [GoodCode][COL-23] FirstOrDefault 로 첫 요소 검색
        return posts.FirstOrDefault(post => post.Id == id);
    }

    public Category? FindCategory(List<Category> categories, string code)
    {
        // [GoodCode][COL-23] FirstOrDefault 로 첫 요소 검색
        return categories.FirstOrDefault(category => category.Code == code);
    }

    public List<string> Titles(ArrayList items)
    {
        var titles = new List<string>();
        // [GoodCode][COL-24] OfType 으로 string 만 순회
        foreach (string title in items.OfType<string>())
        {
            titles.Add(title);
        }
        return titles;
    }

    public List<long> Ids(ArrayList items)
    {
        var ids = new List<long>();
        // [GoodCode][COL-24] OfType 으로 Post 만 순회
        foreach (Post post in items.OfType<Post>())
        {
            ids.Add(post.Id);
        }
        return ids;
    }

    public List<string> Names(ArrayList items)
    {
        var names = new List<string>();
        // [GoodCode][COL-24] OfType 으로 Member 만 순회
        foreach (Member member in items.OfType<Member>())
        {
            names.Add(member.Nickname);
        }
        return names;
    }

    public long TotalBytes(List<Attachment> attachments)
    {
        long total = 0;
        // [GoodCode][COL-25] Select 로 변환한 뒤 순회
        foreach (long bytes in attachments.Select(attachment => attachment.SizeBytes))
        {
            total += bytes;
        }
        return total;
    }

    public int TotalContentLength(List<Comment> comments)
    {
        int total = 0;
        // [GoodCode][COL-25] Select 로 변환한 뒤 순회
        foreach (string text in comments.Select(comment => comment.Content.Trim()))
        {
            total += text.Length;
        }
        return total;
    }

    public int TotalTitleLength(List<Post> posts)
    {
        int total = 0;
        // [GoodCode][COL-25] Select 로 변환한 뒤 순회
        foreach (int length in posts.Select(post => post.Title.Length))
        {
            total += length;
        }
        return total;
    }
}
