using System.Net;
using Board.Api.Domain;
using Board.Api.Repositories;
using Board.Api.Support;

namespace Board.Api.Services;

/// <summary>검색 결과 한 건. Title/Snippet 은 HTML 인코딩 + &lt;mark&gt; 강조된 값.</summary>
public sealed record SearchHit(long PostId, string Title, string Snippet, DateTime CreatedAt);

/// <summary>제목/본문/태그 LIKE 검색.</summary>
public sealed class SearchService
{
    private const int SnippetLength = 120;
    private const int MaxLimit = 50;

    private readonly PostRepository _posts;

    public SearchService(PostRepository posts)
    {
        _posts = posts;
    }

    public List<SearchHit> Search(string? query, int limit)
    {
        string normalized = TextUtils.NormalizeWhitespace(TextUtils.Unescape(query ?? ""));
        if (normalized.Length < 2)
        {
            throw new InvalidInputException("검색어는 2자 이상 입력하세요.");
        }
        string[] keywords = normalized.Split(' ', StringSplitOptions.RemoveEmptyEntries);
        List<Post> posts = _posts.Search(keywords[0], Math.Clamp(limit, 1, MaxLimit));
        var hits = new List<SearchHit>();
        foreach (Post post in posts)
        {
            hits.Add(new SearchHit(
                post.Id,
                KeywordHighlighter.Highlight(post.Title, keywords),
                KeywordHighlighter.Highlight(TextUtils.Truncate(post.Content, SnippetLength), keywords),
                post.CreatedAt));
        }
        return hits;
    }
}

/// <summary>검색 결과에서 검색어를 &lt;mark&gt; 로 감싼다. 원문은 HTML 인코딩한다.</summary>
public static class KeywordHighlighter
{
    public static string Highlight(string text, IEnumerable<string> keywords)
    {
        string result = WebUtility.HtmlEncode(text);
        List<string> list = keywords.ToList();
        int count = list.Count;
        // [GoodCode][CTL-20] 반복 횟수를 변수에 담아 조건식에서 사용
        for (int i = 0; i < count; i++)
        {
            result = Mark(result, list[i]);
        }
        return result;
    }

    private static string Mark(string html, string keyword)
    {
        string encoded = WebUtility.HtmlEncode(keyword);
        if (encoded.Length == 0)
        {
            return html;
        }
        return html.Replace(encoded, "<mark>" + encoded + "</mark>", StringComparison.OrdinalIgnoreCase);
    }
}
