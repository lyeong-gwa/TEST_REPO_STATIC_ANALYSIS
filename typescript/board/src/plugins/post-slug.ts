// 게시글 주소용 슬러그 플러그인
// 레거시 CommonJS 플러그인 형식 (ES 모듈 import/export 없이 require 로 불러온다)
const slugLogger = require('../support/logger').appLogger;

function slugOfPost(post: { id: number; title: string }): string {
  slugLogger.info(`slug made ${post.id}`);
  return `${post.id}-${post.title.trim().replace(/\s+/g, '-')}`;
}

// [BadCode][MOD-01] exports 변수에 직접 대입하면 모듈 밖으로 공개되지 않음
exports = slugOfPost;
exports.pluginName = 'post-slug';
