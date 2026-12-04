const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const logger = require('../src/support/logger');
const { loadConfig } = require('../src/config/env');
const { createContainer } = require('../src/container');
const { PostStatus, statusLabel, statusWeight } = require('../src/domain/post-status');
const { moderationAction } = require('../src/service/content-policy');

logger.setLevel('silent');

function newContainer() {
  const dataDir = fs.mkdtempSync(path.join(os.tmpdir(), 'board-post-'));
  return createContainer(loadConfig({}, { dataDir, seed: true, bannedWords: ['도박'] }));
}

function member(container, loginId) {
  return container.memberRepository.findByLoginId(loginId);
}

test('create stores a published post with normalized tags', () => {
  const container = newContainer();
  const post = container.postService.create(member(container, 'user01'), {
    categoryId: 2,
    title: '  주말 모임  ',
    content: '토요일에 만나요',
    tags: 'a,b,c,d,e,f,a'
  });
  assert.equal(post.title, '주말 모임');
  assert.equal(post.status, PostStatus.PUBLISHED);
  assert.deepEqual(post.tags, ['a', 'b', 'c', 'd', 'e']);
  assert.equal(container.postService.list({}, 2).total, 2);
});

test('content policy rejects banned words, scripts and empty titles', () => {
  const container = newContainer();
  const author = member(container, 'user01');
  assert.throws(() => container.postService.create(author, { categoryId: 2, title: '홍보', content: '도박 사이트' }), { name: 'InvalidInputError' });
  assert.throws(() => container.postService.create(author, { categoryId: 2, title: '제목', content: '본문 <script>x</script>' }), { name: 'InvalidInputError' });
  assert.throws(() => container.postService.create(author, { categoryId: 2, title: ' ', content: '본문' }), { name: 'InvalidInputError' });
  assert.throws(() => container.postService.create(author, { categoryId: 1, title: '공지', content: '일반 회원 공지' }), { name: 'ForbiddenError' });
});

test('get counts views through the buffer', () => {
  const container = newContainer();
  const post = container.postService.get(2, null);
  container.postService.get(2, null);
  assert.equal(container.postService.viewCountOf(post), 2);
  assert.equal(container.viewCountBuffer.flush(), 2);
  assert.equal(post.viewCount, 2);
});

test('authors update and delete their own posts only', () => {
  const container = newContainer();
  const author = member(container, 'user01');
  const other = member(container, 'manager');
  const updated = container.postService.update(author, 2, { content: '수정된 본문' });
  assert.equal(updated.content, '수정된 본문');
  container.contentPolicy.addBannedPattern('^금지');
  assert.throws(() => container.postService.update(author, 2, { title: '금지된 제목' }), { name: 'InvalidInputError' });
  container.postService.remove(author, 2);
  assert.throws(() => container.postService.get(2, other), { name: 'NotFoundError' });
});

test('like is accepted once per member', () => {
  const container = newContainer();
  const admin = member(container, 'admin');
  assert.equal(container.postService.like(admin, 3).likeCount, 1);
  assert.throws(() => container.postService.like(admin, 3), { name: 'DuplicateError' });
});

test('moderators move posts through allowed status transitions', () => {
  const container = newContainer();
  const manager = member(container, 'manager');
  assert.equal(container.postService.changeStatus(manager, 3, PostStatus.HIDDEN).status, PostStatus.HIDDEN);
  assert.throws(() => container.postService.get(3, null), { name: 'NotFoundError' });
  assert.throws(() => container.postService.changeStatus(manager, 3, PostStatus.DRAFT), { name: 'InvalidInputError' });
  assert.throws(() => container.postService.changeStatus(member(container, 'user01'), 2, PostStatus.HIDDEN), { name: 'ForbiddenError' });
});

test('status helpers describe codes', () => {
  assert.equal(statusLabel(PostStatus.PUBLISHED), '게시');
  assert.equal(statusLabel('?'), '알 수 없음');
  assert.equal(statusWeight(PostStatus.PUBLISHED), 3);
  assert.equal(statusWeight('?'), 0);
  assert.equal(moderationAction(12), 'hide');
  assert.equal(moderationAction(5), 'review');
  assert.equal(moderationAction(0), 'none');
});
