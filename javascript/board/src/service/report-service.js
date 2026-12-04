const { toCsv } = require('../support/csv-writer');
const { statusLabel } = require('../domain/post-status');
const { formatDate } = require('../support/date-utils');
const { InvalidInputError } = require('./errors');

const COLUMNS = Object.freeze([
  { key: 'id', header: '번호' },
  { key: 'category', header: '게시판' },
  { key: 'title', header: '제목' },
  { key: 'author', header: '작성자' },
  { key: 'status', header: '상태' },
  { key: 'views', header: '조회수' },
  { key: 'createdAt', header: '작성일' }
]);

function matchesFilter(post, filter) {
  // [GoodCode][COL-11] Object.keys() 로 필터 객체의 자기 속성만 비교
  for (const key of Object.keys(filter)) {
    if (post[key] !== filter[key]) {
      return false;
    }
  }
  return true;
}

/**
 * 관리자용 게시글 리포트 (CSV / JSON).
 */
class ReportService {
  constructor(deps) {
    this.posts = deps.postRepository;
    this.categories = deps.categoryRepository;
    this.members = deps.memberRepository;
  }

  collectRows(filter) {
    const criteria = filter || {};
    const posts = this.posts.findAll(post => matchesFilter(post, criteria));
    const rows = [];
    let index = 0;
    while (index < posts.length) {
      const post = posts[index];
      // [GoodCode][FUN-02] 루프 안에서 함수를 선언하지 않고 메서드 사용
      rows.push(this.toRow(post));
      index += 1;
    }
    return rows;
  }

  toRow(post) {
    const category = this.categories.findById(post.categoryId);
    const author = this.members.findById(post.authorId);
    return {
      id: post.id,
      category: category ? category.name : '-',
      title: post.title,
      author: author ? author.nickname : '-',
      status: statusLabel(post.status),
      views: post.viewCount,
      createdAt: formatDate(post.createdAt)
    };
  }

  build(format, filter) {
    const rows = this.collectRows(filter);
    switch (format) {
      case 'csv':
        return { contentType: 'text/csv; charset=utf-8', body: toCsv(COLUMNS, rows) };
      case 'json':
        return { contentType: 'application/json; charset=utf-8', body: JSON.stringify(rows) };
      // [GoodCode][CTL-03] default 를 마지막에 배치
      default:
        throw new InvalidInputError(`지원하지 않는 리포트 형식입니다: ${format}`);
    }
  }
}

module.exports = { ReportService };
