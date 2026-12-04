using Board.Api.Services;
using Microsoft.AspNetCore.Mvc;

namespace Board.Api.Web;

[ApiController]
[Route("api/search")]
public sealed class SearchController : ControllerBase
{
    private const int DefaultLimit = 20;

    private readonly SearchService _search;

    public SearchController(SearchService search)
    {
        _search = search;
    }

    [HttpGet]
    public ActionResult<List<SearchHit>> Search([FromQuery] string? q, [FromQuery] int? limit)
    {
        return _search.Search(q, limit ?? DefaultLimit);
    }
}
