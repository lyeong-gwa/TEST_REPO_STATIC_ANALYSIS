// 글 주소(슬러그) 생성 플러그인

const logger = require('../support/logger');

function makeSlug(post) {
  const slug = String(post.title).trim().toLowerCase().replace(/\s+/g, '-');
  logger.debug('slug made', { postId: post.id, slug });
  return slug;
}

// [BadCode][MOD-01] exports 변수에 직접 대입하면 모듈 밖으로 공개되지 않음
exports = makeSlug;
exports.pluginName = 'post-slug';
