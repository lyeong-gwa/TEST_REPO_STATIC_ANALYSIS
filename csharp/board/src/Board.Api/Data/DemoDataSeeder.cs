using Board.Api.Config;
using Board.Api.Domain;
using Board.Api.Repositories;
using Board.Api.Support;
using Microsoft.Extensions.Options;

namespace Board.Api.Data;

/// <summary>빈 DB 에 기본 카테고리와 데모 관리자 계정을 넣는다.</summary>
public sealed class DemoDataSeeder
{
    private readonly CategoryRepository _categories;
    private readonly MemberRepository _members;
    private readonly DemoOptions _options;
    private readonly TimeProvider _time;
    private readonly ILogger<DemoDataSeeder> _logger;

    public DemoDataSeeder(
        CategoryRepository categories,
        MemberRepository members,
        IOptions<BoardOptions> options,
        TimeProvider time,
        ILogger<DemoDataSeeder> logger)
    {
        _categories = categories;
        _members = members;
        _options = options.Value.Demo;
        _time = time;
        _logger = logger;
    }

    public void Seed()
    {
        if (!_options.SeedData)
        {
            _logger.LogInformation("초기 데이터 생성을 건너뜁니다.");
            return;
        }
        if (_categories.Count() == 0)
        {
            _categories.Insert(new Category { Code = "notice", Name = "공지사항", SortOrder = 1, Writable = false });
            _categories.Insert(new Category { Code = "free", Name = "자유게시판", SortOrder = 2, Writable = true });
            _categories.Insert(new Category { Code = "qna", Name = "질문과 답변", SortOrder = 3, Writable = true });
            _logger.LogInformation("기본 카테고리 3개를 만들었습니다.");
        }
        if (_options.AdminPassword.Length > 0 && _members.FindByLoginId("admin") == null)
        {
            DateTime now = _time.GetUtcNow().UtcDateTime;
            var admin = new Member
            {
                LoginId = "admin",
                Nickname = "관리자",
                Email = "admin@example.com",
                PasswordHash = PasswordHasher.Hash(_options.AdminPassword),
                Role = MemberRole.Admin,
                CreatedAt = now,
                UpdatedAt = now,
            };
            // [GoodCode][SEC-02] 주민등록번호는 소스가 아닌 설정(환경 변수)에서 읽음
            string residentNo = _options.ResidentNo;
            if (PrivacyMasker.IsValidResidentNo(residentNo))
            {
                admin.ResidentNoMasked = PrivacyMasker.MaskResidentNo(residentNo);
            }
            _members.Insert(admin);
            _logger.LogInformation("데모 관리자 계정을 만들었습니다.");
        }
    }
}
