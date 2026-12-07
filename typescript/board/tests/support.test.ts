import { test } from 'node:test';
import assert from 'node:assert/strict';
import { createSeedStore } from '../src/repository/store';
import { AuditService } from '../src/service/audit-service';
import { lastDays } from '../src/support/date-utils';
import { pageNumbers, parsePage, sortField } from '../src/support/paging';
import { InvalidInputError, parseId } from '../src/support/id-parser';
import { isClosedPost, isBlankPage } from '../src/support/status-checks';
import { clampPage, normalizeKeyword, safeLimit } from '../src/support/page-guards';
import { removeClosedPosts, removeEmptyTags, removeReadNotifications } from '../src/support/list-cleaner';
import { renderComments, renderFiles, renderTags } from '../src/support/render-lists';
import { PERM_DELETE, PERM_READ, PERM_WRITE, canDelete, canRead, canWrite, packPermission } from '../src/support/attachment-permission';
import { splitTags, stripTags, trimEdges } from '../src/support/text-cleaner';
import { isBlank, toFlag, toPageNumber } from '../src/support/input-validator';
import { createLogger } from '../src/support/logger';
import {
  addBonus, addEvent, addStreak, clampPoint, levelPoint, nonNegative, orderedPoint, popularityPoint, roundPoint, weeklyPoint,
} from '../src/service/point-service';
import { createProfile } from '../src/domain/member-profile';
import { findSaved, firstTitles, commentBodies, fileNames, mentionedIn } from '../src/service/saved-list-service';

test('audit service keeps the latest events first', () => {
  const audit = new AuditService();
  for (let i = 1; i <= 3; i++) {
    audit.record({ actorId: i, action: 'LOGIN', target: `member:${i}` });
  }
  assert.deepEqual(audit.recent(2).map((e) => e.actorId), [3, 2]);
  assert.equal(audit.all().length, 3);
  assert.deepEqual(lastDays(2, 86400000 * 3), [86400000 * 2, 86400000 * 3]);
});

test('paging and parameter parsing', () => {
  assert.equal(parsePage('3', 1), 3);
  assert.equal(parsePage('0', 1), 1);
  assert.equal(sortField('likes'), 'likeCount');
  assert.equal(sortField('views'), 'hits');
  assert.equal(sortField('other'), 'createdAt');
  assert.deepEqual(pageNumbers(3, 10, 5), [1, 2, 3, 4, 5]);
  assert.equal(parseId('5'), 5);
  assert.throws(() => parseId('-1'), InvalidInputError);
  assert.equal(clampPage(3, 5), 3);
  assert.equal(clampPage(0, 5), 1);
  assert.equal(safeLimit(500, 100), 100);
  assert.equal(normalizeKeyword(' Hello '), 'hello');
});

test('status checks and list cleaning', () => {
  const store = createSeedStore();
  assert.equal(isClosedPost(store.posts[2]), true);
  assert.equal(isClosedPost(store.posts[0]), false);
  assert.equal(isBlankPage({ items: [], total: 0 }), true);
  assert.equal(isBlankPage({ items: ['a'], total: 1 }), false);
  assert.deepEqual(removeClosedPosts(store.posts.slice()).map((p) => p.id), [1, 2, 4]);
  assert.equal(removeReadNotifications([store.notifications[1], store.notifications[0], store.notifications[2]]).length, 1);
  assert.deepEqual(removeEmptyTags(['a', '', 'b']), ['a', 'b']);
  assert.equal(renderFiles([]), '');
  assert.equal(renderComments([]), '');
  assert.equal(renderTags([]), '');
});

test('permissions, text cleaning, validation', () => {
  assert.equal(packPermission('admin'), 256);
  assert.equal(packPermission('owner'), 16);
  assert.equal(packPermission('moderator'), 8);
  const all = PERM_READ | PERM_WRITE | PERM_DELETE;
  assert.ok(canRead(all));
  assert.ok(canWrite(all));
  assert.ok(canDelete(all));
  assert.ok(!canRead(0));
  assert.equal(stripTags('hello'), 'hello');
  assert.equal(trimEdges('hello'), 'hello');
  assert.deepEqual(splitTags('a'), ['a']);
  assert.equal(isBlank(null), true);
  assert.equal(isBlank(undefined), true);
  assert.equal(toPageNumber('5'), 5);
  assert.equal(toPageNumber(7), 7);
  assert.equal(toFlag('true'), true);
  const lines: string[] = [];
  const logger = createLogger((line) => lines.push(line));
  logger.info('a');
  logger.warn('b');
  assert.deepEqual(lines, ['[INFO] a', '[WARN] b']);
});

test('point calculation', () => {
  assert.equal(weeklyPoint(1, 1, 1), 10);
  assert.equal(clampPoint(5), 5);
  assert.equal(nonNegative(-3), 0);
  assert.equal(roundPoint(2.4), 2);
  assert.equal(addBonus(10, 0), 10);
  assert.equal(addStreak(10, 0), 10);
  assert.equal(addEvent(10, 0), 10);
  assert.equal(orderedPoint(1, 2, 3), 7);
  assert.equal(levelPoint(1, 2, 3), 7);
  assert.equal(popularityPoint(1, 2, 3), 7);
});

test('profile accessors and saved lists', () => {
  const store = createSeedStore();
  const profile = createProfile('닉', 'a@example.com');
  profile.nickname = ' 새닉 ';
  profile.email = ' B@Example.com ';
  profile.intro = '소개';
  assert.equal(profile.nickname, '새닉');
  assert.equal(profile.email, 'b@example.com');
  assert.equal(profile.intro, '소개');
  assert.equal(findSaved(store.posts, 2)?.length, 2);
  assert.equal(mentionedIn(store.comments, '확인')?.length, 1);
  assert.deepEqual(firstTitles([store.posts[0]]), [store.posts[0].title]);
  assert.deepEqual(commentBodies([store.comments[0]]), [store.comments[0].body]);
  assert.deepEqual(fileNames([store.attachments[0]]), ['guide.pdf']);
});
