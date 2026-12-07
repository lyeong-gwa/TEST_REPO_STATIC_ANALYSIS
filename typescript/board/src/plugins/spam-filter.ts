// 스팸 게시글 판별 플러그인
// 레거시 CommonJS 플러그인 형식 (ES 모듈 import/export 없이 require 로 불러온다)
const spamLogger = require('../support/logger').appLogger;

function isSpamPost(post: { id: number; title: string }): boolean {
  const spam = /광고|대출/.test(post.title);
  spamLogger.info(`spam checked ${post.id} ${spam}`);
  return spam;
}

// [BadCode][MOD-01] exports 변수에 직접 대입하면 모듈 밖으로 공개되지 않음
exports = isSpamPost;
exports.pluginName = 'spam-filter';
