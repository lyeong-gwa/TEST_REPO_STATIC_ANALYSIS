const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const logger = require('../src/support/logger');
const { loadConfig } = require('../src/config/env');
const { createContainer } = require('../src/container');

logger.setLevel('silent');

function newContainer(clock) {
  const dataDir = fs.mkdtempSync(path.join(os.tmpdir(), 'board-member-'));
  return createContainer(loadConfig({}, { dataDir, seed: true, clock }));
}

test('join creates a member that can log in and authenticate', () => {
  const container = newContainer();
  const service = container.memberService;
  const member = service.join({ loginId: 'kim_01', nickname: ' 김  철수 ', email: 'kim@example.com', password: 'password!1' });
  assert.equal(member.nickname, '김 철수');
  const session = service.login('kim_01', 'password!1', '127.0.0.1');
  assert.equal(service.authenticate(session.token).id, member.id);
  assert.equal(service.logout(session.token), true);
  assert.equal(service.authenticate(session.token), null);
});

test('join rejects duplicates and invalid input', () => {
  const service = newContainer().memberService;
  assert.throws(() => service.join({ loginId: 'user01', nickname: 'x', email: 'x@example.com', password: 'password01' }), { name: 'DuplicateError' });
  assert.throws(() => service.join({ loginId: 'Bad Id', nickname: 'x', email: 'x@example.com', password: 'password01' }), { name: 'InvalidInputError' });
  assert.throws(() => service.join({ loginId: 'lee_02', nickname: 'x', email: 'not-mail', password: 'password01' }), { name: 'InvalidInputError' });
  assert.throws(() => service.join({ loginId: 'lee_02', nickname: 'x', email: 'x@example.com', password: 'short' }), { name: 'InvalidInputError' });
});

test('login fails with a wrong password and is audited', () => {
  const container = newContainer();
  assert.throws(() => container.memberService.login('user01', 'wrong-password', '10.0.0.5'), { name: 'UnauthorizedError' });
  const actions = container.auditService.recent(5).map(event => event.action);
  assert.ok(actions.includes('LOGIN_FAILED'));
});

test('sessions expire after the configured ttl', () => {
  const clock = { now: 1000000 };
  const container = newContainer(() => clock.now);
  const session = container.memberService.login('user01', 'password01', '127.0.0.1');
  clock.now += 3600001;
  assert.equal(container.memberService.authenticate(session.token), null);
  assert.equal(container.memberService.purgeExpiredSessions(), 0);
});

test('only administrators change roles and moderators deactivate members', () => {
  const container = newContainer();
  const service = container.memberService;
  const admin = container.memberRepository.findByLoginId('admin');
  const manager = container.memberRepository.findByLoginId('manager');
  const user = container.memberRepository.findByLoginId('user01');
  assert.equal(service.canModerate(manager), true);
  assert.equal(service.canModerate(user), false);
  assert.throws(() => service.changeRole(manager, user.id, 'ADMIN'), { name: 'ForbiddenError' });
  assert.equal(service.changeRole(admin, user.id, 'MANAGER').role, 'MANAGER');
  assert.equal(service.deactivate(manager, user.id).active, false);
  assert.throws(() => service.requireMember(999), { name: 'NotFoundError' });
});
