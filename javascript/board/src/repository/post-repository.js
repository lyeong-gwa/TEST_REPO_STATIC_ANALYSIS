const { TableRepository } = require('./memory-table');
const { PostStatus } = require('../domain/post-status');

// 목록 정렬 기준 (같은 값이면 최신 글 먼저)
const SORTERS = Object.freeze({
  createdAt: (a, b) => b.createdAt - a.createdAt || b.id - a.id,
  viewCount: (a, b) => b.viewCount - a.viewCount || b.id - a.id,
  likeCount: (a, b) => b.likeCount - a.likeCount || b.id - a.id,
  title: (a, b) => a.title.localeCompare(b.title) || a.id - b.id
});

function matchesCriteria(post, criteria) {
  if (post.status !== PostStatus.PUBLISHED) {
    return false;
  }
  if (criteria.categoryId && post.categoryId !== criteria.categoryId) {
    return false;
  }
  return true;
}

class PostRepository extends TableRepository {
  constructor() {
    super('posts');
  }

  save(post) {
    post.updatedAt = new Date();
    return super.save(post);
  }

  /**
   * 게시된 글만 조건에 맞게 정렬하여 한 페이지를 돌려준다. 공지는 항상 앞에 둔다.
   */
  findPage(criteria) {
    const matched = this.findAll(post => matchesCriteria(post, criteria));
    const sorter = SORTERS[criteria.sort] || SORTERS.createdAt;
    matched.sort((a, b) => Number(b.notice) - Number(a.notice) || sorter(a, b));
    return {
      total: matched.length,
      items: matched.slice(criteria.offset, criteria.offset + criteria.size)
    };
  }
}

module.exports = { PostRepository };
