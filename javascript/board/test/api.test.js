const { test, before, after } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const logger = require('../src/support/logger');
const { loadConfig } = require('../src/config/env');
const { createContainer } = require('../src/container');
const { createApp } = require('../src/app');

logger.setLevel('silent');

const state = { server: null, baseUrl: '' };

before(async () => {
  const dataDir = fs.mkdtempSync(path.join(os.tmpdir(), 'board-api-'));
  const app = createApp(createContainer(loadConfig({}, { dataDir, seed: true, adminNetworks: '127.0.0.1/32' })));
  await new Promise(resolve => {
    state.server = app.listen(0, '127.0.0.1', resolve);
  });
  state.baseUrl = `http://127.0.0.1:${state.server.address().port}`;
});

after(async () => {
  await new Promise(resolve => state.server.close(resolve));
});

async function call(method, url, options) {
  const settings = options || {};
  const headers = { 'Content-Type': 'application/json' };
  if (settings.token) {
    headers.Authorization = `Bearer ${settings.token}`;
  }
  const response = await fetch(`${state.baseUrl}${url}`, {
    method,
    headers,
    body: settings.body ? JSON.stringify(settings.body) : undefined
  });
  const text = await response.text();
  const isJson = (response.headers.get('content-type') || '').includes('application/json');
  return { status: response.status, headers: response.headers, body: isJson && text ? JSON.parse(text) : text };
}

async function login(loginId, password) {
  const response = await call('POST', '/api/members/login', { body: { loginId, password } });
  assert.equal(response.status, 200);
  return response.body.token;
}

test('health endpoint reports the package version', async () => {
  const response = await call('GET', '/health');
  assert.equal(response.status, 200);
  assert.equal(response.body.status, 'UP');
  assert.equal(response.body.version, '1.0.0');
  assert.equal(response.body.build, 'board@1.0.0');
  assert.ok(response.headers.get('x-request-id'));
});

test('a member joins, writes a post, comments and searches', async () => {
  const joined = await call('POST', '/api/members', {
    body: { loginId: 'park_77', nickname: '박영희', email: 'park@example.com', password: 'password77' }
  });
  assert.equal(joined.status, 201);
  const token = await login('park_77', 'password77');

  const created = await call('POST', '/api/posts', {
    token,
    body: { categoryId: 2, title: '스터디 모집', content: 'express 스터디원을 모집합니다', tags: 'study,express' }
  });
  assert.equal(created.status, 201);
  assert.equal(created.headers.get('location'), `/api/posts/${created.body.id}`);

  const detail = await call('GET', `/api/posts/${created.body.id}`);
  assert.equal(detail.body.viewCount, 1);
  assert.equal(detail.body.status, '게시');
  assert.equal(detail.body.visibility, 'public');

  const comment = await call('POST', `/api/posts/${created.body.id}/comments`, { token, body: { content: '참여하고 싶어요' } });
  assert.equal(comment.status, 201);
  const threads = await call('GET', `/api/posts/${created.body.id}/comments`);
  assert.equal(threads.body.length, 1);
  assert.equal(threads.body[0].replies.length, 0);

  const search = await call('GET', '/api/search?q=express');
  assert.equal(search.status, 200);
  assert.ok(search.body.items.some(hit => hit.post.id === created.body.id));

  const list = await call('GET', '/api/posts?categoryId=2&size=1');
  assert.equal(list.body.items.length, 1);
  assert.ok(list.body.total >= 2);
});

test('authentication and validation errors use the error format', async () => {
  const anonymous = await call('POST', '/api/posts', { body: { categoryId: 2, title: 't', content: 'c' } });
  assert.equal(anonymous.status, 401);
  assert.equal(anonymous.body.code, 'UNAUTHORIZED');
  const missing = await call('GET', '/api/posts/9999');
  assert.equal(missing.status, 404);
  const unknownPath = await call('GET', '/api/unknown');
  assert.equal(unknownPath.status, 404);
  assert.equal(unknownPath.body.code, 'NOT_FOUND');
  const shortQuery = await call('GET', '/api/search?q=a');
  assert.equal(shortQuery.status, 400);
});

test('administrators use the admin api from an allowed address', async () => {
  const userToken = await login('user01', 'password01');
  const denied = await call('GET', '/api/admin/stats', { token: userToken });
  assert.equal(denied.status, 403);

  const adminToken = await login('admin', 'admin1234!');
  const stats = await call('GET', '/api/admin/stats', { token: adminToken });
  assert.equal(stats.status, 200);
  assert.ok(stats.body.posts.published >= 3);

  const report = await call('GET', '/api/admin/reports/posts?format=csv', { token: adminToken });
  assert.equal(report.status, 200);
  assert.match(report.body, /^번호,게시판,제목/);

  const flushed = await call('POST', '/api/admin/maintenance/flush-views', { token: adminToken });
  assert.equal(flushed.status, 200);
  assert.equal(typeof flushed.body.flushed, 'number');

  const audit = await call('GET', '/api/admin/audit?limit=3', { token: adminToken });
  assert.equal(audit.body.length, 3);

  const categories = await call('POST', '/api/categories', { token: adminToken, body: { code: 'market', name: '중고 장터' } });
  assert.equal(categories.status, 201);
  const writable = await call('GET', '/api/categories?writable=true');
  assert.deepEqual(writable.body.map(category => category.code), ['free', 'qna', 'market']);
});

test('server entry point starts on a free port and stops on request', async () => {
  const { start } = require('../src/server');
  const dataDir = fs.mkdtempSync(path.join(os.tmpdir(), 'board-server-'));
  const server = start({ port: 0, seed: false, logLevel: 'silent', dataDir });
  await new Promise(resolve => server.once('listening', resolve));
  const response = await fetch(`http://127.0.0.1:${server.address().port}/health`);
  assert.equal(response.status, 200);
  await new Promise(resolve => server.close(resolve));
});
