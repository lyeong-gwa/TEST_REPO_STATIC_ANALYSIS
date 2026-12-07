// 조회수 증가 플러그인

const logger = require('../support/logger');

function countHit(post) {
  logger.debug('hit counted', { postId: post.id });
  return post.hits + 1;
}

// [GoodCode][MOD-01] module.exports 에 대입
module.exports = countHit;
module.exports.pluginName = 'hit-counter';
