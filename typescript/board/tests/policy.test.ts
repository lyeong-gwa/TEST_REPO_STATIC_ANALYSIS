import { test } from 'node:test';
import assert from 'node:assert/strict';
import { createSeedStore } from '../src/repository/store';
import { buildMemberCard, earnRate, gradeTitle, remainingWrites, upgradeGrade } from '../src/service/grade-policy';
import { daysLeft, orderPins, stickyRow } from '../src/service/pinned-post';
import { parseScore, mergeFeeds, streakBonus, ActivityEntry } from '../src/service/activity-feed';
import { reportAction } from '../src/service/content-policy';
import { channelOf, markRead, unreadOf } from '../src/service/notification-service';
import { statusLabel } from '../src/domain/post-status';
import { countByStatus } from '../src/service/statistics-service';
import { badgeLabel, gradeOf, notifyOptions } from '../src/domain/member-grade';
import { pageSizeFor, normalizePage, topPosts, recentComments, hotTags } from '../src/service/ranking-service';
import { eventLabels } from '../src/service/post-events';
import { listNotices, listPopular, listRecent } from '../src/service/board-listing';

test('grade policy', () => {
  const store = createSeedStore();
  assert.equal(earnRate('VIP'), 0.03);
  assert.equal(earnRate('BASIC'), 0.01);
  assert.equal(gradeTitle('VIP'), '브이아이피');
  assert.equal(gradeTitle('BASIC'), '일반');
  assert.equal(remainingWrites(10, 3), 7);
  assert.equal(remainingWrites(10, 12), 0);
  assert.equal(buildMemberCard(store.members[1]).bonus, 15);
  assert.equal(upgradeGrade(store.members[1]), 'VIP');
  assert.equal(upgradeGrade(store.members[2]), 'BASIC');
  assert.equal(gradeOf(1500), 'VIP');
  assert.equal(badgeLabel(3), 'Lv.3');
  assert.equal(notifyOptions('a@example.com')?.push, true);
});

test('pinned posts and activity feed', () => {
  const pins = [
    { postId: 1, title: 'a', expiresAt: 30 },
    { postId: 2, title: 'b', expiresAt: 10 },
  ];
  assert.deepEqual(orderPins(pins).map((p) => p.postId), [2, 1]);
  assert.equal(stickyRow(7).sticky, true);
  assert.equal(daysLeft(100, 0), false);
  assert.equal(parseScore('12'), 12);
  const base = [new ActivityEntry(1, 1, 5)];
  assert.equal(mergeFeeds(base, []).length, 1);
  assert.equal(streakBonus(3), 1);
});

test('report action, notification channel, status labels', () => {
  const store = createSeedStore();
  assert.equal(reportAction(12), 'review');
  assert.equal(reportAction(3), 'none');
  assert.equal(channelOf('COMMENT'), 'inbox');
  assert.equal(channelOf('NOTICE'), 'email');
  const unread = unreadOf(store.notifications, store.members[1]);
  assert.equal(unread.length, 1);
  assert.equal(markRead(unread[0]).read, true);
  assert.equal(statusLabel('OPEN'), '공개');
  assert.equal(statusLabel('DRAFT'), '임시저장/숨김');
  assert.equal(countByStatus(store.posts).open, 3);
  assert.equal(countByStatus(store.posts).deleted, 0);
});

test('event labels', () => {
  assert.deepEqual(eventLabels('COMMENT'), ['댓글']);
  assert.deepEqual(eventLabels('REPORT'), ['신고', '좋아요']);
  assert.deepEqual(eventLabels('OTHER'), ['기타']);
});

test('ranking and listing', () => {
  const store = createSeedStore();
  assert.equal(pageSizeFor(11), 10);
  assert.equal(pageSizeFor(5), 5);
  assert.equal(normalizePage(3), 3);
  assert.equal(normalizePage(0), 1);
  assert.equal(topPosts(store.posts, false).length, 4);
  assert.equal(recentComments(store.comments, false).length, 3);
  assert.deepEqual(hotTags(['a', 'b', 'c'], false), ['a', 'b', 'c']);
  assert.equal(listNotices(1)[0].title, '공지사항');
  assert.equal(listPopular(1, 3).length, 3);
  assert.equal(listRecent(1, 7).since, 7);
});
