const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const logger = require('../src/support/logger');
const { loadConfig } = require('../src/config/env');
const { createContainer } = require('../src/container');
const { commentRatio, averageViews } = require('../src/service/statistics-service');

logger.setLevel('silent');

function newContainer() {
  const dataDir = fs.mkdtempSync(path.join(os.tmpdir(), 'board-stats-'));
  return createContainer(loadConfig({}, { dataDir, seed: true }));
}

test('summary counts members, posts, comments and views', () => {
  const container = newContainer();
  const user = container.memberRepository.findByLoginId('user01');
  container.postService.create(user, { categoryId: 2, title: '임시 글', content: '나중에 게시', draft: true });
  container.commentService.add(user, 1, { content: '확인했습니다' });
  container.postService.get(3, null);
  container.postService.get(3, null);
  container.viewCountBuffer.flush();
  const summary = container.statisticsService.summary(Date.now());
  assert.equal(summary.members, 3);
  assert.equal(summary.posts.published, 3);
  assert.equal(summary.posts.draft, 1);
  assert.equal(summary.comments, 1);
  assert.equal(summary.topPosts[0].id, 3);
  assert.equal(summary.daily.length, 7);
  assert.equal(summary.daily[6].count, 4);
});

test('ratio and average helpers handle empty input', () => {
  assert.equal(commentRatio(0, 5), 0);
  assert.equal(commentRatio(3, 2), 0.67);
  assert.equal(averageViews([]), 0);
  assert.equal(averageViews([{ viewCount: 3 }, { viewCount: 4 }]), 3);
});

test('post report is produced as csv and json', () => {
  const container = newContainer();
  const csv = container.reportService.build('csv', { categoryId: 3 });
  assert.equal(csv.contentType, 'text/csv; charset=utf-8');
  const lines = csv.body.trim().split('\n');
  assert.equal(lines[0], '번호,게시판,제목,작성자,상태,조회수,작성일');
  assert.match(lines[1], /^3,질문과 답변,Node\.js 버전 질문,홍길동,게시,0,\d{4}-\d{2}-\d{2}$/);
  const json = JSON.parse(container.reportService.build('json').body);
  assert.equal(json.length, 3);
  assert.throws(() => container.reportService.build('xml'), { name: 'InvalidInputError' });
});

test('audit log returns the most recent events first', () => {
  const container = newContainer();
  container.auditService.record({ actorId: 1, action: 'A', source: 'test' });
  container.auditService.record({ actorId: 1, action: 'B', source: 'test' });
  container.auditService.record({ actorId: 2, action: 'C', source: 'test' });
  assert.deepEqual(container.auditService.recent(2).map(event => event.action), ['C', 'B']);
  assert.equal(container.auditService.recent(10).length, 3);
  assert.equal(container.auditService.findByActor(1).length, 2);
  assert.equal(container.auditService.recent(1)[0].source, 'test');
});
