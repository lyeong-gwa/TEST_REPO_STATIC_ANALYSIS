// 글 주소(슬러그) 생성 플러그인

const logger = require('../support/logger');

function makeSlug(post) {
  const slug = String(post.title).trim().toLowerCase().replace(/\s+/g, '-');
  logger.debug('slug made', { postId: post.id, slug });
  return slug;
}

// [GoodCode][MOD-01] module.exports 에 대입
module.exports = makeSlug;
module.exports.pluginName = 'post-slug';
