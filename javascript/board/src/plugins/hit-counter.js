// 조회수 증가 플러그인

const logger = require('../support/logger');

function countHit(post) {
  logger.debug('hit counted', { postId: post.id });
  return post.hits + 1;
}

// [BadCode][MOD-01] exports 변수에 직접 대입하면 모듈 밖으로 공개되지 않음
exports = countHit;
exports.pluginName = 'hit-counter';
