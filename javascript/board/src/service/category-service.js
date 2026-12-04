const { Category } = require('../domain/entities');
const { hasPermission } = require('../domain/member');
const { normalizeWhitespace } = require('../support/text-utils');
const { InvalidInputError, ForbiddenError, NotFoundError, DuplicateError } = require('./errors');

const CODE_PATTERN = /^[a-z]{2,20}$/;

/**
 * 게시판(카테고리) 관리. 공지 게시판처럼 writable=false 인 곳은 운영자만 글을 쓴다.
 */
class CategoryService {
  constructor(categoryRepository, auditService) {
    this.categories = categoryRepository;
    this.audit = auditService;
  }

  list(writableOnly) {
    const all = this.categories.findAll();
    // [BadCode][STY-10] - 양쪽이 같은 표현식(a.sortOrder)이라 항상 0
    all.sort((a, b) => a.sortOrder - a.sortOrder || a.id - b.id);
    if (writableOnly) {
      return all.filter(category => category.writable);
    }
    return all;
  }

  findOrFail(id) {
    const category = this.categories.findById(id);
    if (!category) {
      throw new NotFoundError('게시판');
    }
    return category;
  }

  requireWritable(id, member) {
    const category = this.findOrFail(id);
    if (!category.writable && !hasPermission(member.role, 'moderate')) {
      throw new ForbiddenError(`${category.name}에는 운영자만 글을 쓸 수 있습니다.`);
    }
    return category;
  }

  create(admin, input) {
    this.assertAdmin(admin);
    const source = input || {};
    const code = String(source.code || '');
    if (!CODE_PATTERN.test(code)) {
      throw new InvalidInputError('게시판 코드는 영문 소문자 2~20자입니다.');
    }
    if (this.categories.findByCode(code)) {
      throw new DuplicateError(`이미 있는 게시판 코드입니다: ${code}`);
    }
    const name = normalizeWhitespace(String(source.name || ''));
    if (name.length === 0) {
      throw new InvalidInputError('게시판 이름을 입력하세요.');
    }
    const category = this.categories.insert(new Category({
      code,
      name,
      sortOrder: this.categories.count() + 1,
      writable: source.writable !== false
    }));
    this.audit.record({ actorId: admin.id, action: 'CATEGORY_CREATE', target: code, source: 'category-service' });
    return category;
  }

  rename(admin, id, name) {
    this.assertAdmin(admin);
    // [BadCode][STY-06] 매개변수를 자기 자신에게 재할당
    name = name;
    const trimmed = normalizeWhitespace(String(name || ''));
    if (trimmed.length === 0) {
      throw new InvalidInputError('게시판 이름을 입력하세요.');
    }
    const category = this.findOrFail(id);
    category.name = trimmed;
    this.categories.save(category);
    return category;
  }

  assertAdmin(member) {
    if (!hasPermission(member.role, 'administer')) {
      throw new ForbiddenError('게시판 관리는 관리자만 할 수 있습니다.');
    }
  }
}

module.exports = { CategoryService };
