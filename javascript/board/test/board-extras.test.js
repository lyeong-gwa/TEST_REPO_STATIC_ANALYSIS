const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { once } = require('node:events');
const { createProfile } = require('../src/domain/member-profile');
const permission = require('../src/support/attachment-permission.cjs');
const { stripTags, trimEdges, splitTags } = require('../src/support/text-cleaner');
const { welcomeMessage, commentNotice, reportNotice } = require('../src/service/notice-message');
const point = require('../src/service/point-service');
const bookmarks = require('../src/service/saved-list-service');
const { copyAttachment, archiveAttachment, mirrorAttachment } = require('../src/support/attachment-copier');
const { listNotices, listPopular, listRecent } = require('../src/service/board-listing');
const { gradeOf, badgeOf, notifyOptionsOf } = require('../src/domain/member-grade');
const ranking = require('../src/service/ranking-service');
const drafts = require('../src/service/draft-service');
const { isBlank, toPageNumber, toFlag } = require('../src/support/input-validator');
const { cardLine, postHeader, fileLine } = require('../src/support/member-card');
const { buildNotices, buildMails, buildPushes } = require('../src/service/notification-sender');
const { sumQuantity, replyDepth, totalViews } = require('../src/support/recursion-helpers');

test('profile accessors trim and cap what is stored', () => {
  const profile = createProfile({ nickname: '처음', email: 'a@b.c', intro: '' });
  profile.nickname = '  새이름 ';
  profile.email = ' Kim@Example.COM ';
  profile.intro = 'x'.repeat(250);
  assert.equal(profile.nickname, '새이름');
  assert.equal(profile.email, 'kim@example.com');
  assert.equal(profile.intro.length, 200);
});

test('attachment permission bits combine role flags and rights', () => {
  assert.equal(permission.packPermission('admin', permission.PERM_READ), 260);
  assert.equal(permission.packPermission('owner', permission.PERM_WRITE), 18);
  assert.equal(permission.packPermission('moderator', permission.PERM_DELETE), 9);
  assert.equal(permission.packPermission('member', permission.PERM_READ), 4);
  assert.ok(permission.canRead(7));
  assert.ok(permission.canWrite(7));
  assert.ok(permission.canDelete(7));
  assert.ok(!permission.canRead(0));
  assert.ok(!permission.canWrite(0));
  assert.ok(!permission.canDelete(0));
});

test('text cleaner leaves plain text untouched', () => {
  assert.equal(stripTags('공지 사항'), '공지 사항');
  assert.equal(trimEdges('본문'), '본문');
  assert.deepEqual(splitTags('java'), ['java']);
});

test('notice messages mention the board and the subject', () => {
  assert.ok(welcomeMessage('홍길동', '공지').startsWith('[공지] 게시판'));
  assert.ok(commentNotice('홍길동', '첫 글').startsWith('[댓글] 첫 글'));
  assert.ok(reportNotice('광고', 2).startsWith('[신고 2건]'));
});

test('point rules add up activity points', () => {
  assert.equal(point.weeklyPoint(0, 0, 0), 5);
  assert.equal(point.clampPoint(5000), point.MAX_POINT);
  assert.equal(point.nonNegative(-4), 0);
  assert.equal(point.roundPoint(4.4), 4);
  assert.equal(point.addBonus(10, 0), 10);
  assert.equal(point.addStreak(10, 0), 10);
  assert.equal(point.addEvent(10, { point: 0 }), 10);
  assert.equal(point.orderedPoint(1, 2, 3), 7);
  assert.equal(point.levelPoint(1, 2, 3), 7);
  assert.equal(point.popularityPoint(1, 2, 3), 7);
});

test('bookmark helpers pick the matching rows', () => {
  const rows = [{ memberId: 1, postId: 7 }];
  assert.equal(bookmarks.bookmarksOf(rows, 1).length, 1);
  assert.equal(bookmarks.tagsOf(rows, 7).length, 1);
  assert.equal(bookmarks.mentionsOf([{ text: '안녕 @kim' }], 'kim').length, 1);
  assert.deepEqual(bookmarks.firstTitles([{ title: '글' }]), ['글']);
  assert.deepEqual(bookmarks.authorNames([{ author: '홍' }]), ['홍']);
  assert.deepEqual(bookmarks.storedNames([{ storedName: 'a.png' }]), ['a.png']);
});

test('attachment copier streams a file to its target', async () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'board-copy-'));
  const from = path.join(dir, 'a.txt');
  fs.writeFileSync(from, 'hello');
  await once(copyAttachment(from, path.join(dir, 'b.txt')), 'finish');
  await once(archiveAttachment(from, path.join(dir, 'c.txt')), 'finish');
  await once(mirrorAttachment(from, path.join(dir, 'd.txt')), 'finish');
  for (const name of ['b.txt', 'c.txt', 'd.txt']) {
    assert.equal(fs.readFileSync(path.join(dir, name), 'utf8'), 'hello');
  }
  fs.rmSync(dir, { recursive: true, force: true });
});

test('board listing builds list rows', () => {
  assert.equal(listNotices(1).length, 1);
  assert.equal(listPopular(1, 3).length, 3);
  assert.equal(listRecent(1, 7).boardId, 1);
});

test('member grade helpers', () => {
  assert.equal(gradeOf(2000), 'VIP');
  assert.equal(gradeOf(10), 'NORMAL');
  assert.equal(badgeOf(3), 'Lv.3');
  assert.equal(notifyOptionsOf('a@b.c').push, true);
});

test('ranking helpers', () => {
  assert.equal(ranking.limitFor(20), 10);
  assert.equal(ranking.limitFor(3), 3);
  assert.equal(ranking.windowFor(5), 5);
  assert.equal(ranking.windowFor(0), 1);
  assert.deepEqual(ranking.topPosts([1, 2, 3], false), [1, 2, 3]);
  assert.deepEqual(ranking.recentComments([1, 2, 3], false), [1, 2, 3]);
  assert.deepEqual(ranking.hotTags(['a', 'b'], false), ['a', 'b']);
});

test('draft service keeps and removes drafts', () => {
  const list = [];
  drafts.submitDraft(list, { id: 1 });
  assert.equal(list.length, 1);
  const archive = [];
  drafts.shelveDraft(archive, { id: 2 });
  assert.equal(archive.length, 1);
  drafts.removeDraft(list, 1);
  assert.equal(list.length, 0);
  assert.equal(drafts.openDraft(1).stage, 'OPEN');
  assert.equal(drafts.lockDraft(1).lockState, 'LOCKED');
  assert.equal(drafts.publishDraft(1).exposure, 'PUBLIC');
  assert.equal(drafts.defaultQuery().page, 1);
  assert.equal(drafts.defaultPaging().offset, 20);
  assert.equal(drafts.defaultSort().order, 'desc');
});

test('input validator reads blanks, numbers and flags', () => {
  assert.equal(isBlank(null), true);
  assert.equal(isBlank(undefined), true);
  assert.equal(toPageNumber('3'), 3);
  assert.equal(toFlag('true'), true);
});

test('member cards print a one line summary', () => {
  assert.equal(cardLine({ name: '홍', id: 1 }), '홍(1)');
  assert.equal(postHeader({ title: '글', author: '홍' }), '글 - 홍');
  assert.equal(fileLine({ filename: 'a.png', bytes: 3 }), 'a.png [3]');
});

test('notification sender builds one entry per target', () => {
  assert.equal(buildNotices([{ id: 1 }, { id: 2 }], 'reply').length, 2);
  assert.equal(buildMails([{ email: 'a@b.c' }], '안내').length, 1);
  assert.equal(buildPushes([{ token: 't' }], '안녕').length, 1);
});

test('recursive helpers stop at zero', () => {
  assert.equal(sumQuantity(0), 0);
  assert.equal(replyDepth(0), 0);
  assert.equal(totalViews(0), 0);
});
