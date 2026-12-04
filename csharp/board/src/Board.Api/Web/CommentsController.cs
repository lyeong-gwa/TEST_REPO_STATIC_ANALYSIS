using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Web.Dtos;
using Microsoft.AspNetCore.Mvc;

namespace Board.Api.Web;

[ApiController]
[Route("api/posts/{postId:long}/comments")]
public sealed class CommentsController : ControllerBase
{
    private readonly CommentService _comments;

    public CommentsController(CommentService comments)
    {
        _comments = comments;
    }

    [HttpGet]
    public ActionResult<List<CommentResponse>> List(long postId)
    {
        return _comments.List(postId).Select(CommentResponse.From).ToList();
    }

    [HttpPost]
    public ActionResult<CommentResponse> Add(long postId, CommentRequest request)
    {
        Comment comment = _comments.Add(Request.MemberId(), postId, request, HttpContext.ClientIp());
        return StatusCode(StatusCodes.Status201Created, CommentResponse.From(comment));
    }

    [HttpDelete("{commentId:long}")]
    public IActionResult Delete(long postId, long commentId)
    {
        Comment? target = _comments.List(postId).FirstOrDefault(c => c.Id == commentId);
        if (target == null)
        {
            return NotFound(new ErrorResponse("NOT_FOUND", "댓글을 찾을 수 없습니다."));
        }
        _comments.Delete(Request.MemberId(), target.Id);
        return NoContent();
    }
}
