import { test } from 'node:test';
import assert from 'node:assert/strict';
import { createSeedStore } from '../src/repository/store';
import { AttachmentService } from '../src/service/attachment-service';
import { MemberService } from '../src/service/member-service';
import { PostService } from '../src/service/post-service';
import { AuditService } from '../src/service/audit-service';
import { ForbiddenError, NotFoundError } from '../src/service/errors';
import { createLogger } from '../src/support/logger';
import { ModerationService } from '../src/service/moderation-service';
import { BookmarkService, bookmarkBadge, bookmarkLabel, bookmarkTooltip } from '../src/service/bookmark-service';
import { lockDraft, openDraft, publishDraft, defaultPaging, defaultQuery, defaultSort, removeDraft } from '../src/service/draft-service';

test('member, post and attachment services', () => {
  const store = createSeedStore();
  const logger = createLogger(() => undefined);
  const members = new MemberService(store, logger);
  const attachments = new AttachmentService(store, logger);
  const posts = new PostService(store, new AuditService());

  assert.equal(members.get(1).name, '김관리');
  assert.throws(() => members.get(99), NotFoundError);
  assert.equal(members.register('신규', 'new@example.com').id, 4);
  assert.equal(members.deactivate(4).active, false);

  assert.equal(attachments.find(1).name, 'guide.pdf');
  assert.throws(() => attachments.find(99), NotFoundError);
  assert.equal(attachments.register(2, 'a.txt', 100).postId, 2);
  assert.throws(() => attachments.register(2, 'big.bin', 99999999), RangeError);

  const author = store.members[1];
  const post = posts.create(author, '새 글', '본문', 2);
  assert.equal(posts.get(post.id).title, '새 글');
  assert.equal(posts.canEdit(post, store.members[2]), false);
  assert.throws(() => posts.remove(store.members[2], post.id), ForbiddenError);
  assert.equal(posts.remove(author, post.id).status, 'DELETED');
});

test('moderation service', () => {
  const store = createSeedStore();
  const moderation = new ModerationService();
  assert.equal(moderation.hidePost(store.posts[0], true).status, 'HIDDEN');
  assert.equal(moderation.restorePost(store.posts[0], true).status, 'OPEN');
  assert.equal(moderation.lockComments([store.comments[0]], true), 1);
  assert.equal(moderation.reviewReport({ id: 1, postId: 1, reporterId: 2, valid: true, severe: true }), 'ACCEPTED');
  assert.equal(moderation.escalate(store.comments[0], { moderator: true }), 'REVIEW');
  assert.equal(moderation.notifyTarget([1], true), 'WATCHERS');
  assert.ok(moderation.history.length > 0);
});

test('bookmarks and drafts', () => {
  const entry = { memberId: 1, postId: 2, title: '제목', url: '/posts/2', comments: 5 };
  assert.equal(bookmarkLabel(entry, (t) => `<${t}>`), '<제목>');
  assert.equal(bookmarkTooltip(entry, (t) => `#${t}`), '#2');
  assert.equal(bookmarkBadge(entry, (n) => `(${n})`), '(5)');
  const bookmarks = new BookmarkService();
  bookmarks.add(entry);
  assert.equal(bookmarks.size(), 1);

  assert.equal(openDraft(1).stage, 'OPEN');
  assert.equal(lockDraft(1).lockState, 'LOCKED');
  assert.equal(publishDraft(1).exposure, 'PUBLIC');
  assert.deepEqual(defaultQuery(), { page: 1, size: 10 });
  assert.deepEqual(defaultPaging(), { offset: 20, limit: 10 });
  assert.deepEqual(defaultSort(), { field: 'created', order: 'desc' });
  const drafts = [{ id: 1 }, { id: 2 }];
  assert.equal(removeDraft(drafts, 1).id, 1);
  assert.equal(drafts.length, 1);
});
