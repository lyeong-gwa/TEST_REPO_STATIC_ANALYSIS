using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Support;
using Board.Api.Web.Dtos;
using Microsoft.AspNetCore.Mvc;

namespace Board.Api.Web;

[ApiController]
[Route("api/posts")]
public sealed class PostsController : ControllerBase
{
    private readonly PostService _posts;

    public PostsController(PostService posts)
    {
        _posts = posts;
    }

    [HttpGet]
    public ActionResult<PageResponse<PostSummaryResponse>> List(
        [FromQuery] string? category,
        [FromQuery] string? page,
        [FromQuery] string? size)
    {
        return _posts.List(category, PageQuery.Parse(page, size));
    }

    [HttpGet("{id:long}")]
    public ActionResult<PostResponse> Get(long id)
    {
        return PostResponse.From(_posts.Get(id, true));
    }

    [HttpPost]
    public ActionResult<PostResponse> Create(PostCreateRequest request)
    {
        Post post = _posts.Create(Request.MemberId(), request);
        return CreatedAtAction(nameof(Get), new { id = post.Id }, PostResponse.From(post));
    }

    [HttpPut("{id:long}")]
    public ActionResult<PostResponse> Update(long id, PostUpdateRequest request)
    {
        return PostResponse.From(_posts.Update(Request.MemberId(), id, request));
    }

    [HttpDelete("{id:long}")]
    public IActionResult Delete(long id)
    {
        _posts.Delete(Request.MemberId(), id);
        return NoContent();
    }

    [HttpPost("{id:long}/like")]
    public IActionResult Like(long id)
    {
        int likes = _posts.Like(Request.MemberId(), id);
        return Ok(new { likes });
    }
}
