const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const logger = require('../src/support/logger');
const { loadConfig } = require('../src/config/env');
const { createContainer } = require('../src/container');
const { render, templateFor } = require('../src/service/notification-service');

logger.setLevel('silent');

function newContainer() {
  const dataDir = fs.mkdtempSync(path.join(os.tmpdir(), 'board-comment-'));
  return createContainer(loadConfig({}, { dataDir, seed: true }));
}

test('comments and one level of replies form threads', () => {
  const container = newContainer();
  const admin = container.memberRepository.findByLoginId('admin');
  const user = container.memberRepository.findByLoginId('user01');
  const root = container.commentService.add(admin, 2, { content: '환영합니다' });
  const reply = container.commentService.add(user, 2, { content: '감사합니다', parentId: root.id });
  assert.throws(() => container.commentService.add(admin, 2, { content: '답글의 답글', parentId: reply.id }), { name: 'InvalidInputError' });
  const threads = container.commentService.listForPost(2);
  assert.equal(threads.length, 1);
  assert.equal(threads[0].replies[0].id, reply.id);
});

test('commenting on another member post creates a notification', () => {
  const container = newContainer();
  const admin = container.memberRepository.findByLoginId('admin');
  const user = container.memberRepository.findByLoginId('user01');
  container.commentService.add(admin, 3, { content: '네, 잘 동작합니다.' });
  const notifications = container.notificationService.listFor(user.id, true);
  assert.equal(notifications.length, 1);
  assert.equal(notifications[0].message, '관리자님이 "Node.js 버전 질문" 글에 댓글을 남겼습니다.');
  assert.equal(notifications[0].channel, 'inbox');
  assert.equal(container.notificationService.markRead(user.id, notifications[0].id).read, true);
  assert.equal(container.notificationService.listFor(user.id, true).length, 0);
});

test('only the author or a moderator removes a comment', () => {
  const container = newContainer();
  const admin = container.memberRepository.findByLoginId('admin');
  const user = container.memberRepository.findByLoginId('user01');
  const comment = container.commentService.add(user, 2, { content: '지울 댓글' });
  assert.throws(() => container.commentService.remove(user, 999), { name: 'NotFoundError' });
  assert.throws(() => container.commentService.remove(container.memberRepository.findByLoginId('manager'), 999), { name: 'NotFoundError' });
  const removed = container.commentService.remove(admin, comment.id);
  assert.equal(removed.deleted, true);
  assert.equal(container.commentService.remove(admin, comment.id).content, '삭제된 댓글입니다.');
  assert.throws(() => container.commentService.add(user, 2, { content: ' ' }), { name: 'InvalidInputError' });
});

test('notification templates fill placeholders and keep unknown ones', () => {
  assert.equal(render(templateFor('NOTICE'), { title: '점검 안내' }), '새 공지: 점검 안내');
  assert.equal(render('{a} / { b } / {c}', { a: 1, b: 'x' }), '1 / x / {c}');
  assert.equal(templateFor('UNKNOWN'), '{message}');
});

test('failed deliveries are retried', () => {
  const container = newContainer();
  const attempts = { count: 0 };
  container.notificationService.useSender(() => {
    attempts.count += 1;
    if (attempts.count < 3) {
      throw new Error('temporary failure');
    }
  });
  const notification = container.notificationService.notify(1, 'LIKE', { nickname: '홍길동', title: '안내' });
  assert.equal(notification.delivered, true);
  assert.equal(attempts.count, 3);
  assert.deepEqual(container.notificationService.registerWebhook('https://hooks.example.com/board'), ['https://hooks.example.com/board']);
  assert.throws(() => container.notificationService.registerWebhook('not a url'), { name: 'InvalidInputError' });
});
