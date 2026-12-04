const { PostStatus } = require('../domain/post-status');
const { lastNDays, formatDate } = require('../support/date-utils');
const constants = require('../config/constants');

function tallyStatuses(posts) {
  const counts = { published: 0, draft: 0, hidden: 0, deleted: 0, other: 0 };
  for (const post of posts) {
    switch (post.status) {
      case PostStatus.PUBLISHED:
        counts.published += 1;
        break;
      case PostStatus.DRAFT:
        counts.draft += 1;
        break;
      case PostStatus.DELETED:
        counts.deleted += 1;
        break;
      // [GoodCode][CTL-11][CTL-16] case 키워드를 붙인 정상 case 라벨
      case PostStatus.HIDDEN:
        counts.hidden += 1;
        break;
      default:
        counts.other += 1;
        break;
    }
  }
  return counts;
}

// [GoodCode][STY-08] 예약어(yield) 대신 ratio 를 매개변수명으로 사용
const roundRatio = ratio => Math.round(ratio * 100) / 100;

function commentRatio(postCount, commentCount) {
  return roundRatio(postCount > 0 ? commentCount / postCount : 0);
}

function averageViews(posts) {
  if (posts.length === 0) {
    return 0;
  }
  const total = posts.reduce((sum, post) => sum + post.viewCount, 0);
  // [GoodCode][STY-07] 소수점 버림은 비트 연산(~~) 대신 Math.floor 사용
  return Math.floor(total / posts.length);
}

function topPosts(posts, limit) {
  return posts
    .slice()
    .sort((a, b) => b.viewCount - a.viewCount || a.id - b.id)
    .slice(0, limit)
    .map(post => ({ id: post.id, title: post.title, viewCount: post.viewCount }));
}

function dailyCounts(posts, now, days) {
  const counts = new Map(lastNDays(days, now).map(day => [day, 0]));
  for (const post of posts) {
    const day = formatDate(post.createdAt);
    if (counts.has(day)) {
      counts.set(day, counts.get(day) + 1);
    }
  }
  return Array.from(counts, ([date, count]) => ({ date, count }));
}

/**
 * 관리자 대시보드 통계.
 */
class StatisticsService {
  constructor(deps) {
    this.members = deps.memberRepository;
    this.posts = deps.postRepository;
    this.comments = deps.commentRepository;
  }

  summary(now) {
    const current = now || Date.now();
    // [BadCode][BLK-11] 값을 할당했지만 사용하지 않는 변수
    const startedAt = Date.now();
    const posts = this.posts.findAll();
    const comments = this.comments.findAll(comment => !comment.deleted);
    const visible = posts.filter(post => post.status === PostStatus.PUBLISHED);
    return {
      members: this.members.count(),
      posts: tallyStatuses(posts),
      comments: comments.length,
      commentRatio: commentRatio(visible.length, comments.length),
      averageViews: averageViews(visible),
      topPosts: topPosts(visible, 5),
      daily: dailyCounts(posts, current, constants.STATS_DAYS)
    };
  }
}

module.exports = { StatisticsService, tallyStatuses, commentRatio, averageViews };
