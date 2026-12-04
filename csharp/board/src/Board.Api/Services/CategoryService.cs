using Board.Api.Domain;
using Board.Api.Repositories;

namespace Board.Api.Services;

/// <summary>카테고리 조회/생성과 글쓰기 권한 확인.</summary>
public sealed class CategoryService
{
    private readonly CategoryRepository _categories;
    private readonly AuditService _audit;

    public CategoryService(CategoryRepository categories, AuditService audit)
    {
        _categories = categories;
        _audit = audit;
    }

    public List<Category> All()
    {
        return _categories.FindAll();
    }

    public Category Get(long id)
    {
        return _categories.FindById(id) ?? throw new NotFoundException("카테고리를 찾을 수 없습니다.");
    }

    public Category GetByCode(string? code)
    {
        Category? category = code == null ? null : _categories.FindByCode(code);
        return category ?? throw new NotFoundException("카테고리를 찾을 수 없습니다.");
    }

    /// <summary>회원이 글을 쓸 수 있는 카테고리인지 확인한다.</summary>
    public Category RequireWritable(string? code, Member author)
    {
        Category category = GetByCode(code);
        if (!category.Writable && !author.IsAdmin)
        {
            throw new ForbiddenException("이 게시판에는 관리자만 글을 쓸 수 있습니다.");
        }
        return category;
    }

    public Category Create(Member admin, string? code, string? name, int sortOrder)
    {
        if (!admin.IsAdmin)
        {
            throw new ForbiddenException("관리자만 카테고리를 만들 수 있습니다.");
        }
        string trimmedCode = (code ?? "").Trim();
        if (trimmedCode.Length == 0 || string.IsNullOrWhiteSpace(name))
        {
            throw new InvalidInputException("코드와 이름을 입력하세요.");
        }
        if (_categories.FindByCode(trimmedCode) != null)
        {
            throw new DuplicateException("이미 있는 카테고리 코드입니다.");
        }
        var category = new Category { Code = trimmedCode, Name = name.Trim(), SortOrder = sortOrder, Writable = true };
        category.Id = _categories.Insert(category);
        _audit.Record(admin.Id, "CATEGORY_CREATE", trimmedCode, null);
        return category;
    }
}
