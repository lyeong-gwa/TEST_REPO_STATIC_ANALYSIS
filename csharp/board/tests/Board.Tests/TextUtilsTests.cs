using Board.Api.Support;

namespace Board.Tests;

public class TextUtilsTests
{
    [Fact]
    public void NormalizeWhitespace_trims_and_collapses()
    {
        Assert.Equal("hello world", TextUtils.NormalizeWhitespace("   hello \t\n  world  "));
        Assert.Equal("", TextUtils.NormalizeWhitespace("    "));
    }

    [Fact]
    public void SplitTags_lowercases_dedupes_and_limits()
    {
        List<string> tags = TextUtils.SplitTags(" C# , dotnet,c#,,  Board ");
        Assert.Equal(new[] { "c#", "dotnet", "board" }, tags);

        string many = string.Join(",", Enumerable.Range(1, 15).Select(n => "t" + n));
        Assert.Equal(10, TextUtils.SplitTags(many).Count);
        Assert.Empty(TextUtils.SplitTags(null));
    }

    [Fact]
    public void Unescape_removes_backslashes()
    {
        Assert.Equal("a,b \"c\"", TextUtils.Unescape("a\\,b \\\"c\\\""));
        Assert.Equal("trailing\\", TextUtils.Unescape("trailing\\"));
    }

    [Fact]
    public void Truncate_adds_ellipsis_only_when_needed()
    {
        Assert.Equal("abc", TextUtils.Truncate("abc", 5));
        Assert.Equal("abcde...", TextUtils.Truncate("abcdefgh", 5));
    }

    [Fact]
    public void DisplayWidth_counts_hangul_as_two()
    {
        Assert.Equal(4, TextUtils.DisplayWidth("abcd"));
        Assert.Equal(6, TextUtils.DisplayWidth("게시판"));
    }
}
