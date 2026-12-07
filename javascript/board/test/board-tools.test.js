const test = require('node:test');
const assert = require('node:assert/strict');
const { purgeClosedPosts, dropReadNotifications, removeBlankTags } = require('../src/support/list-cleaner');
const { sumScores } = require('../src/support/score-formulas');
const { PAGE_LIMITS, UPLOAD_LIMITS, NOTIFY_LIMITS } = require('../src/config/board-limits');
const { totalWords, totalHits, totalLikes } = require('../src/support/stat-counters');
const { memberLabel, breadcrumb, notificationTarget } = require('../src/support/notice-formatter');
const { clampPage, safeLimit, normalizeKeyword } = require('../src/support/page-guards');
const { isClosedPost, isBlankPage, isSameReader } = require('../src/support/status-checks');
const { buildMemberQuery, buildPostStatsQuery, buildCommentQuery } = require('../src/repository/report-queries');

test('list cleaner removes the matching entries in place', () => {
  const posts = purgeClosedPosts([{ id: 1, closed: true }, { id: 2, closed: false }, { id: 3, closed: true }]);
  assert.deepEqual(posts.map(post => post.id), [2]);
  const notifications = dropReadNotifications([{ read: true }, { read: false }, { read: true }]);
  assert.equal(notifications.length, 1);
  assert.deepEqual(removeBlankTags(['node', '', 'express', ' ']), ['node', 'express']);
});

test('score formulas and limits', () => {
  assert.equal(sumScores([1, 2, 3]), 6);
  assert.equal(PAGE_LIMITS.postsPerPage, 20);
  assert.equal(UPLOAD_LIMITS.maxFiles, 5);
  assert.equal(NOTIFY_LIMITS.retention, 90);
});

test('stat counters add up post fields', () => {
  const posts = [{ wordCount: 3, hits: 10, likes: 1 }, { wordCount: 4, hits: 5, likes: 2 }];
  assert.equal(totalWords(posts), 7);
  assert.equal(totalHits(posts), 15);
  assert.equal(totalLikes(posts), 3);
});

test('notice formatter handles the empty cases', () => {
  assert.equal(memberLabel({ name: '홍길동', address: '' }), '홍길동');
  assert.equal(breadcrumb([]), '>');
  assert.equal(notificationTarget({ memberId: null }), 'ALL');
});

test('page guards keep values in range', () => {
  assert.equal(clampPage(0, 5), 1);
  assert.equal(clampPage(9, 5), 5);
  assert.equal(safeLimit(500, 100), 100);
  assert.equal(normalizeKeyword('  Node '), 'node');
});

test('status checks', () => {
  assert.equal(isClosedPost({ status: 'CLOSED' }), true);
  assert.equal(isClosedPost({ status: 'OPEN' }), false);
  assert.equal(isBlankPage({ items: [], total: 0 }), true);
  assert.equal(isBlankPage({ items: [1], total: 1 }), false);
  assert.equal(isSameReader({ memberId: 1, postId: 2 }, { memberId: 1, postId: 2 }), true);
  assert.equal(isSameReader({ memberId: 1, postId: 2 }, { memberId: 3, postId: 2 }), false);
});

test('report queries are select statements', () => {
  for (const sql of [buildMemberQuery(), buildPostStatsQuery(), buildCommentQuery()]) {
    assert.ok(sql.startsWith('SELECT'));
  }
});
