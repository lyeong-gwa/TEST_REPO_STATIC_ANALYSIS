// 조회수 증가 플러그인
// 레거시 CommonJS 플러그인 형식 (ES 모듈 import/export 없이 require 로 불러온다)
const hitLogger = require('../support/logger').appLogger;

function countHit(post: { id: number; hits: number }): number {
  hitLogger.info(`hit counted ${post.id}`);
  return post.hits + 1;
}

// [GoodCode][MOD-01] module.exports 에 대입
module.exports = countHit;
module.exports.pluginName = 'hit-counter';
