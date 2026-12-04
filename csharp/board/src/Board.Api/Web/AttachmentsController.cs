using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Web.Dtos;
using Microsoft.AspNetCore.Mvc;

namespace Board.Api.Web;

[ApiController]
public sealed class AttachmentsController : ControllerBase
{
    private readonly AttachmentService _attachments;

    public AttachmentsController(AttachmentService attachments)
    {
        _attachments = attachments;
    }

    [HttpGet("api/posts/{postId:long}/attachments")]
    public ActionResult<List<AttachmentResponse>> List(long postId)
    {
        return _attachments.ListByPost(postId).Select(AttachmentResponse.From).ToList();
    }

    [HttpPost("api/posts/{postId:long}/attachments")]
    public ActionResult<AttachmentResponse> Upload(long postId, IFormFile file)
    {
        Attachment attachment;
        using (Stream content = file.OpenReadStream())
        {
            attachment = _attachments.Store(Request.MemberId(), postId, file.FileName, file.ContentType, content);
        }
        return StatusCode(StatusCodes.Status201Created, AttachmentResponse.From(attachment));
    }

    [HttpGet("api/attachments/{id:long}")]
    public IActionResult Download(long id)
    {
        Attachment attachment = _attachments.Get(id);
        return PhysicalFile(_attachments.PathOf(attachment), attachment.ContentType, attachment.OriginalName);
    }

    [HttpGet("api/attachments/{id:long}/checksum")]
    public IActionResult Checksum(long id)
    {
        return Ok(new { sha256 = _attachments.ComputeChecksum(id) });
    }

    [HttpDelete("api/attachments/{id:long}")]
    public IActionResult Delete(long id)
    {
        _attachments.Delete(Request.MemberId(), id);
        return NoContent();
    }
}
