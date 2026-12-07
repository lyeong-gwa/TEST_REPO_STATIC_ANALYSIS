// 스팸 글 판별 플러그인

const logger = require('../support/logger');

const SPAM_WORDS = ['casino', 'viagra', 'loan'];

function isSpam(post) {
  const text = `${post.title} ${post.body}`.toLowerCase();
  const spam = SPAM_WORDS.some(word => text.includes(word));
  logger.debug('spam checked', { postId: post.id, spam });
  return spam;
}

// [GoodCode][MOD-01] module.exports 에 대입
module.exports = isSpam;
module.exports.pluginName = 'spam-filter';
