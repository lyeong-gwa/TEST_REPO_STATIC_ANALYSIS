using System.Globalization;
using System.Net;
using Board.Api.Services;
using Board.Api.Support;
using Board.Api.Web;

namespace Board.Tests;

public class SupportTests
{
    [Fact]
    public void FileNames_sanitize_and_extension()
    {
        Assert.Equal("photo.png", FileNames.Sanitize("../../photo.png"));
        Assert.Equal("a_b.txt", FileNames.Sanitize("a:b.txt"));
        Assert.Equal("png", FileNames.Extension("Photo.PNG"));
        Assert.Equal("", FileNames.Extension("README"));
    }

    [Fact]
    public void FileNames_unique_name_keeps_extension()
    {
        string name = FileNames.UniqueStoredName(Path.GetTempPath(), "txt");
        Assert.EndsWith(".txt", name);
        Assert.Equal(36, name.Length);
    }

    [Fact]
    public void PasswordHasher_round_trip()
    {
        string hash = PasswordHasher.Hash("password-1234");
        Assert.True(PasswordHasher.Verify("password-1234", hash));
        Assert.False(PasswordHasher.Verify("password-9999", hash));
        Assert.False(PasswordHasher.Verify("password-1234", "broken"));
    }

    [Fact]
    public void PrivacyMasker_masks_resident_no_and_email()
    {
        string residentNo = FakeResidentNo(new DateOnly(1990, 1, 1), '1');
        Assert.True(PrivacyMasker.IsValidResidentNo(residentNo));
        Assert.False(PrivacyMasker.IsValidResidentNo("19900101"));
        Assert.Equal("900101-1******", PrivacyMasker.MaskResidentNo(residentNo));
        Assert.Equal("h****@example.com", PrivacyMasker.MaskEmail("hello@example.com"));
    }

    [Fact]
    public void IpAddressMatcher_matches_mapped_addresses()
    {
        var allowed = new[] { IPAddress.Loopback.ToString() };
        Assert.True(IpAddressMatcher.IsAllowed(allowed, IPAddress.Loopback.MapToIPv6()));
        Assert.False(IpAddressMatcher.IsAllowed(allowed, IPAddress.Broadcast));
        Assert.False(IpAddressMatcher.IsAllowed(allowed, null));
    }

    [Fact]
    public void KeywordHighlighter_encodes_and_marks()
    {
        string html = KeywordHighlighter.Highlight("<b>Board</b> notice", new[] { "board", "notice" });
        Assert.Equal("&lt;b&gt;<mark>board</mark>&lt;/b&gt; <mark>notice</mark>", html);
    }

    [Fact]
    public void WriteRow_escapes_special_characters()
    {
        using (var buffer = new StringWriter(CultureInfo.InvariantCulture))
        {
            var csv = new CsvWriter(buffer);
            csv.WriteRow(new[] { "1", "plain", "a,b", "say \"hi\"", null });
            Assert.Equal("1,plain,\"a,b\",\"say \"\"hi\"\"\",\r\n", buffer.ToString());
            Assert.Equal(1, csv.Rows);
        }
    }

    [Fact]
    public void ParseLine_reads_quoted_fields()
    {
        List<string> fields = CsvWriter.ParseLine("1,\"a,b\",\"say \"\"hi\"\"\",");
        Assert.Equal(new[] { "1", "a,b", "say \"hi\"", "" }, fields);
    }

    [Theory]
    [InlineData("abc", "-5", 1, 20)]
    [InlineData("3", "10", 3, 10)]
    [InlineData(null, "500", 1, 100)]
    public void Parse_uses_defaults_for_invalid_values(string? page, string? size, int expectedPage, int expectedSize)
    {
        PageQuery query = PageQuery.Parse(page, size);
        Assert.Equal(expectedPage, query.Page);
        Assert.Equal(expectedSize, query.Size);
    }

    [Fact]
    public void Offset_and_total_pages()
    {
        var query = new PageQuery(3, 10);
        Assert.Equal(20, query.Offset);
        Assert.Equal(3, query.TotalPages(25));
        Assert.Equal(1, query.TotalPages(0));
    }

    /// <summary>테스트용 가짜 주민등록번호를 생년월일로부터 만든다 (실존 번호 아님).</summary>
    private static string FakeResidentNo(DateOnly birth, char genderDigit)
    {
        return birth.ToString("yyMMdd", CultureInfo.InvariantCulture) + "-" + genderDigit + new string('0', 6);
    }
}
