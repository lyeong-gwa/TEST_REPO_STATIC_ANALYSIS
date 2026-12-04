using Board.Api.Domain;
using Board.Api.Services;
using Board.Api.Web.Dtos;
using Microsoft.AspNetCore.Mvc;

namespace Board.Api.Web;

[ApiController]
[Route("api/categories")]
public sealed class CategoriesController : ControllerBase
{
    private readonly CategoryService _categories;
    private readonly MemberService _members;

    public CategoriesController(CategoryService categories, MemberService members)
    {
        _categories = categories;
        _members = members;
    }

    [HttpGet]
    public ActionResult<List<CategoryResponse>> List()
    {
        return _categories.All().Select(CategoryResponse.From).ToList();
    }

    [HttpPost]
    public ActionResult<CategoryResponse> Create(CategoryRequest request)
    {
        Member admin = _members.RequireActive(Request.MemberId());
        Category category = _categories.Create(admin, request.Code, request.Name, request.SortOrder);
        return StatusCode(StatusCodes.Status201Created, CategoryResponse.From(category));
    }
}
