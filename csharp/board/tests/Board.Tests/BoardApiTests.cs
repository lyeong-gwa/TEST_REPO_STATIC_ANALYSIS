using System.Net;
using System.Net.Http.Json;
using System.Text.Json;
using Board.Api.Web;

namespace Board.Tests;

public sealed class BoardApiTests : IClassFixture<BoardApiFactory>
{
    private readonly BoardApiFactory _factory;

    public BoardApiTests(BoardApiFactory factory)
    {
        _factory = factory;
    }

    [Fact]
    public async Task Join_login_post_comment_search_flow()
    {
        HttpClient client = _factory.CreateClient();

        HttpResponseMessage joined = await client.PostAsJsonAsync("/api/members", new
        {
            loginId = "apiuser",
            password = "password-1234",
            nickname = "API 사용자",
            email = "apiuser@example.com",
        });
        Assert.Equal(HttpStatusCode.Created, joined.StatusCode);

        HttpResponseMessage login = await client.PostAsJsonAsync("/api/members/login", new { loginId = "apiuser", password = "password-1234" });
        login.EnsureSuccessStatusCode();
        JsonElement member = await login.Content.ReadFromJsonAsync<JsonElement>();
        string memberId = member.GetProperty("id").GetInt64().ToString(System.Globalization.CultureInfo.InvariantCulture);
        Assert.Equal("a******@example.com", member.GetProperty("email").GetString());

        using var create = new HttpRequestMessage(HttpMethod.Post, "/api/posts")
        {
            Content = JsonContent.Create(new { categoryCode = "free", title = "통합 테스트 글", content = "WebApplicationFactory 본문", tags = "test" }),
        };
        create.Headers.Add(RequestContextExtensions.MemberIdHeader, memberId);
        HttpResponseMessage created = await client.SendAsync(create);
        Assert.Equal(HttpStatusCode.Created, created.StatusCode);
        long postId = (await created.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetInt64();

        using var comment = new HttpRequestMessage(HttpMethod.Post, "/api/posts/" + postId + "/comments")
        {
            Content = JsonContent.Create(new { content = "첫 댓글" }),
        };
        comment.Headers.Add(RequestContextExtensions.MemberIdHeader, memberId);
        Assert.Equal(HttpStatusCode.Created, (await client.SendAsync(comment)).StatusCode);

        JsonElement comments = await client.GetFromJsonAsync<JsonElement>("/api/posts/" + postId + "/comments");
        Assert.Equal(1, comments.GetArrayLength());

        JsonElement post = await client.GetFromJsonAsync<JsonElement>("/api/posts/" + postId);
        Assert.Equal("통합 테스트 글", post.GetProperty("title").GetString());

        JsonElement hits = await client.GetFromJsonAsync<JsonElement>("/api/search?q=" + Uri.EscapeDataString("통합"));
        Assert.Equal(1, hits.GetArrayLength());

        JsonElement page = await client.GetFromJsonAsync<JsonElement>("/api/posts?category=free&page=abc");
        Assert.Equal(1, page.GetProperty("page").GetInt32());
        Assert.True(page.GetProperty("total").GetInt64() >= 1);
    }

    [Fact]
    public async Task Errors_are_mapped_to_status_codes()
    {
        HttpClient client = _factory.CreateClient();

        HttpResponseMessage missing = await client.GetAsync("/api/posts/987654");
        Assert.Equal(HttpStatusCode.NotFound, missing.StatusCode);
        JsonElement error = await missing.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal("NOT_FOUND", error.GetProperty("code").GetString());

        HttpResponseMessage badJoin = await client.PostAsJsonAsync("/api/members", new { loginId = "x", password = "p" });
        Assert.Equal(HttpStatusCode.BadRequest, badJoin.StatusCode);

        HttpResponseMessage anonymous = await client.PostAsJsonAsync("/api/posts", new { categoryCode = "free", title = "t", content = "c" });
        Assert.Equal(HttpStatusCode.Forbidden, anonymous.StatusCode);
    }

    [Fact]
    public async Task Categories_are_seeded()
    {
        HttpClient client = _factory.CreateClient();
        JsonElement categories = await client.GetFromJsonAsync<JsonElement>("/api/categories");
        Assert.Equal(3, categories.GetArrayLength());
        Assert.Equal("notice", categories[0].GetProperty("code").GetString());
    }
}
