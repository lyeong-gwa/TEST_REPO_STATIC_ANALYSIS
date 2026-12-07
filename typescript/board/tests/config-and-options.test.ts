import { test } from 'node:test';
import assert from 'node:assert/strict';
import { NOTIFY_LIMITS, PAGE_LIMITS, UPLOAD_LIMITS } from '../src/config/board-limits';
import { DEFAULT_OPTIONS, lastPageNumber, pinSlotsFree, replyModeLabel } from '../src/service/board-options';
import { SORT_LABELS, mergeTitles, recentTitles, shortTitle, sortLabel, sortTitles, toSummary } from '../src/support/title-list';
import { UPLOAD_RULES, allowedNames, formatSize } from '../src/support/upload-info';
import { createSeedStore } from '../src/repository/store';

test('limits keep the effective values', () => {
  assert.equal(PAGE_LIMITS.postsPerPage, 20);
  assert.equal(PAGE_LIMITS.commentsPerPage, 50);
  assert.equal(UPLOAD_LIMITS.maxFiles, 5);
  assert.equal(UPLOAD_LIMITS.maxBytes, 5242880);
  assert.equal(NOTIFY_LIMITS.retention, 90);
  assert.equal(NOTIFY_LIMITS.perMember, 200);
});

test('board options and labels', () => {
  assert.equal(DEFAULT_OPTIONS.title, '자유게시판');
  assert.equal(DEFAULT_OPTIONS.pageSize, 10);
  assert.equal(lastPageNumber(500), 50);
  assert.equal(pinSlotsFree(3, 5), true);
  assert.equal(replyModeLabel('ALL'), '모두 허용');
  assert.equal(replyModeLabel('MEMBER'), '회원만');
  assert.equal(SORT_LABELS.latest, '최신순');
  assert.equal(sortLabel('views'), '조회순');
  assert.equal(sortLabel('unknown'), '기본순');
});

test('title list helpers', () => {
  const posts = createSeedStore().posts;
  assert.deepEqual(mergeTitles(['a'], []), ['a']);
  assert.deepEqual(recentTitles(posts, 2), [posts[3].title, posts[2].title]);
  assert.equal(shortTitle('짧은 제목', false), '짧은 제목');
  assert.deepEqual(sortTitles(['a', 'b']), ['b', 'a']);
  assert.equal(toSummary(posts[0]).tagCount, 2);
  assert.equal(UPLOAD_RULES.maxFiles, 5);
  assert.equal(formatSize(2048), '2048 KB');
  assert.equal(formatSize(2097152), '2097152 MB');
  assert.deepEqual(allowedNames(['a'], []), ['a']);
});
