const logger = require('../support/logger');

/**
 * 조회수를 메모리에 모았다가 주기적으로 반영한다 (요청마다 저장하지 않기 위해).
 */
class ViewCountBuffer {
  constructor(postRepository, intervalMs) {
    this.posts = postRepository;
    this.intervalMs = intervalMs;
    this.pending = new Map();
    this.timer = null;
  }

  increment(postId) {
    this.pending.set(postId, this.pendingFor(postId) + 1);
  }

  pendingFor(postId) {
    return this.pending.get(postId) || 0;
  }

  flush() {
    const entries = Array.from(this.pending.entries());
    this.pending.clear();
    let applied = 0;
    for (const [postId, delta] of entries) {
      const post = this.posts.findById(postId);
      if (post) {
        post.viewCount += delta;
        applied += delta;
      }
    }
    return applied;
  }

  safeFlush() {
    try {
      this.flush();
      // [GoodCode][BLK-09] 반영 실패를 로그로 남김
    } catch (error) {
      logger.error('view count flush failed', { reason: error.message });
    }
  }

  start() {
    if (this.timer) {
      return;
    }
    this.timer = setInterval(() => this.safeFlush(), this.intervalMs);
    this.timer.unref();
  }

  stop() {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
    }
    this.safeFlush();
    logger.info('view count buffer stopped', { intervalMs: this.intervalMs });
  }
}

module.exports = { ViewCountBuffer };
