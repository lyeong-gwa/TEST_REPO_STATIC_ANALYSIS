// 스팸 글 판별 플러그인

const logger = require('../support/logger');

const SPAM_WORDS = ['casino', 'viagra', 'loan'];

function isSpam(post) {
  const text = `${post.title} ${post.body}`.toLowerCase();
  const spam = SPAM_WORDS.some(word => text.includes(word));
  logger.debug('spam checked', { postId: post.id, spam });
  return spam;
}

// [BadCode][MOD-01] exports 변수에 직접 대입하면 모듈 밖으로 공개되지 않음
exports = isSpam;
exports.pluginName = 'spam-filter';
