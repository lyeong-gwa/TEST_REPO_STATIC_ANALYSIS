const { PostStatus } = require('./post-status');

// [GoodCode][STY-08] 예약어(private) 대신 hidden 을 매개변수명으로 사용
const visibilityOf = hidden => hidden ? 'private' : 'public';

/**
 * 게시글.
 */
class Post {
  constructor(props) {
    const source = props || {};
    this.id = source.id || null;
    this.categoryId = source.categoryId;
    this.authorId = source.authorId;
    this.title = source.title || '';
    this.content = source.content || '';
    this.status = source.status || PostStatus.DRAFT;
    this.viewCount = source.viewCount || 0;
    this.likedBy = [];
    this.likeCount = 0;
    this.notice = Boolean(source.notice);
    this.tags = Array.isArray(source.tags) ? source.tags.slice() : [];
    this.createdAt = source.createdAt || new Date();
    this.updatedAt = this.createdAt;
  }

  get title() {
    return this.titleText;
  }

  set title(value) {
    // [GoodCode][FUN-03] setter 는 값 설정만 하고 값을 반환하지 않음
    this.titleText = String(value).trim();
  }

  get visibility() {
    return visibilityOf(this.status !== PostStatus.PUBLISHED);
  }

  isNotice() {
    return this.notice;
  }
}

module.exports = { Post };
