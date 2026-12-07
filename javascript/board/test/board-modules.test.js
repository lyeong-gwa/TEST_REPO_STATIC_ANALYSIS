const test = require('node:test');
const assert = require('node:assert/strict');
const feed = require('../src/service/activity-feed');
const grades = require('../src/service/grade-policy');
const pins = require('../src/service/pinned-post');
const events = require('../src/service/post-events');
const options = require('../src/service/board-options');
const draftCache = require('../src/support/draft-cache');
const postSummary = require('../src/support/post-summary');
const titleList = require('../src/support/title-list');
const uploadInfo = require('../src/support/upload-info');

test('activity feed totals and ranks member activity', () => {
  const entries = [{ id: 1, score: 1 }, { id: 2, score: 2 }];
  assert.equal(feed.sumScores(entries), 3);
  assert.equal(feed.totalScore(entries), 3);
  assert.equal(feed.parseScore('7'), 7);
  assert.deepEqual(feed.rankEntries(entries).map(entry => entry.id), [1, 2]);
  assert.equal(feed.feedLabel({ label: '<b>x</b>' }), 'bx/b');
});

test('grade policy gives rates, labels and upload allowance', () => {
  assert.equal(grades.pointRate('VIP'), 0.05);
  assert.equal(grades.pointRate('GOLD'), 0.03);
  assert.equal(grades.gradeLabel('VIP'), '최우수');
  assert.equal(grades.bonusTotal(), 560);
  assert.equal(grades.uploadsLeft('VIP', 10), 40);
  assert.equal(grades.buildMemberCard({ id: 1, nickname: 'kim', grade: 'VIP' }).bonus, 560);
});

test('pinned posts keep their display order', () => {
  const ordered = pins.orderPins([{ order: 2, postId: 1 }, { order: 1, postId: 2 }]);
  assert.deepEqual(ordered.map(pin => pin.postId), [2, 1]);
  assert.deepEqual(pins.releaseExpired([{ expiresAt: 1, postId: 9 }, { expiresAt: 9, postId: 8 }], 5), [9]);
  assert.equal(pins.toRow({ postId: 1, title: 't', expiresAt: 2, order: 3 }).badge, '공지');
  assert.equal(pins.createSlots(2).length, 3);
});

test('post events weigh and label events', () => {
  assert.equal(events.eventWeight('COMMENT'), 2);
  assert.equal(events.eventWeight('?'), 0);
  assert.equal(events.eventLimit(5), 5);
  assert.equal(events.eventLimit(-1), 20);
  assert.equal(events.dispatchWithRetry(() => true, {}, 2), true);
  assert.deepEqual(events.labelEvents([{ type: 'REPORT', postId: 1 }]), ['REPORT#1']);
});

test('board options expose default options and labels', () => {
  assert.equal(options.DEFAULT_OPTIONS.title, '자유게시판');
  assert.equal(options.replyModeLabel('ALL'), '모두 허용');
  assert.equal(options.hasPinRoom(1), true);
  assert.deepEqual(options.mergeOptions({ a: 1 }, { b: 2 }), { a: 1, b: 2 });
});

test('draft cache and post summary modules are loaded', () => {
  assert.equal(typeof draftCache.cachedPostTitle, 'function');
  assert.equal(typeof draftCache.withUnit, 'function');
  assert.equal(typeof postSummary.summarizePost, 'function');
  assert.equal(typeof postSummary.summarizeAll, 'function');
});

test('title list formats and sorts titles', () => {
  assert.deepEqual(titleList.lastTitles([{ title: 'a' }, { title: 'b' }], 1), ['b']);
  assert.equal(titleList.shortTitle('abc', false), 'abc');
  assert.equal(titleList.countByAuthor([{ authorId: 1 }, { authorId: 2 }], 1), 1);
  assert.deepEqual(titleList.sortTitles(['b', 'a', 'c']), ['a', 'b', 'c']);
});

test('upload info sums and formats attachment sizes', () => {
  const uploads = [{ size: 1 }, { size: 2 }];
  assert.equal(uploadInfo.sumSizes(uploads), 3);
  assert.equal(uploadInfo.averageSize(uploads), 1.5);
  assert.equal(uploadInfo.formatSize(2097152), '2.0MB');
  assert.equal(uploadInfo.normalizeMirror('http://a.b/c'), 'http://a.b/c');
});
