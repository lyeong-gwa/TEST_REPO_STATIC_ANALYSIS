const test = require('node:test');
const assert = require('node:assert/strict');
const { ModerationService, fileReport, canComment, reportStatus } = require('../src/service/moderation-service');
const { BookmarkService, bookmarkLabel, bookmarkTooltip, bookmarkBadge } = require('../src/service/bookmark-service');

test('moderation actions are recorded in the history', () => {
  const moderation = new ModerationService();
  const post = moderation.hide({ id: 7, hidden: false }, { admin: true });
  assert.equal(post.hidden, true);
  assert.equal(moderation.restore(post, { admin: true }).hidden, false);
  assert.equal(moderation.lockComments([{ id: 1, locked: false }]), 1);
  assert.deepEqual(moderation.history.map(entry => entry.action), ['hide', 'restore']);
});

test('report review and escalation levels', () => {
  const moderation = new ModerationService();
  assert.equal(moderation.review({ id: 1, valid: true }, { admin: true }), 'ACCEPTED');
  assert.equal(moderation.escalate({ id: 2, reported: true }, { moderator: true }), 'REVIEW');
  assert.equal(moderation.noticeTarget({ author: 'kim' }, ['a']), 'WATCHERS');
  assert.equal(moderation.history.length, 2);
});

test('duplicate reports and blocked members are refused', async () => {
  const store = [{ postId: 1, reporterId: 5 }];
  assert.equal(await fileReport(store, { postId: 1, reporterId: 5 }), false);
  assert.equal(await reportStatus(store, { postId: 1, reporterId: 5 }), 'DUPLICATE');
  assert.equal(await canComment([9], 9), false);
  assert.equal(store.length, 1);
});

test('bookmark service stores one entry per member and post', () => {
  const bookmarks = new BookmarkService();
  bookmarks.add(1, 10, ' HTTP://Example.com/a ');
  bookmarks.add(1, 10, 'http://example.com/b');
  bookmarks.add(2, 10, 'http://example.com/a');
  assert.equal(bookmarks.size(), 2);
  assert.equal(bookmarks.label({ memberId: 2, postId: 10 }), '2:10');
  assert.equal(bookmarks.isValid({ memberId: 0, postId: 1 }), false);
});

test('bookmark labels accept a custom formatter', () => {
  const entry = { title: 'abc', addedAt: '2026-12-07', comments: 3 };
  assert.equal(bookmarkLabel(entry, text => text.toUpperCase()), 'ABC');
  assert.equal(bookmarkTooltip(entry, text => text.slice(0, 4)), '2026');
  assert.equal(bookmarkBadge(entry, count => `#${count}`), '#3');
});
