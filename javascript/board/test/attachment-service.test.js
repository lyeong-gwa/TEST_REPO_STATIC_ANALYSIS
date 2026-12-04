const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const logger = require('../src/support/logger');
const { loadConfig } = require('../src/config/env');
const { createContainer } = require('../src/container');

logger.setLevel('silent');

function newContainer() {
  const dataDir = fs.mkdtempSync(path.join(os.tmpdir(), 'board-attach-'));
  return createContainer(loadConfig({}, { dataDir, seed: true }));
}

function upload(fileName, text) {
  return { fileName, contentType: 'text/plain', dataBase64: Buffer.from(text, 'utf8').toString('base64') };
}

test('attachments are stored on disk and can be opened', () => {
  const container = newContainer();
  const user = container.memberRepository.findByLoginId('user01');
  const attachment = container.attachmentService.store(user, 2, upload('메모.txt', '첨부 내용'));
  assert.equal(attachment.sizeBytes, Buffer.byteLength('첨부 내용'));
  const opened = container.attachmentService.open(attachment.id);
  assert.equal(fs.readFileSync(opened.filePath, 'utf8'), '첨부 내용');
  assert.equal(container.attachmentService.listForPost(2).length, 1);
});

test('attachments are validated', () => {
  const container = newContainer();
  const user = container.memberRepository.findByLoginId('user01');
  const admin = container.memberRepository.findByLoginId('admin');
  assert.throws(() => container.attachmentService.store(user, 2, upload('virus.exe', 'x')), { name: 'InvalidInputError' });
  assert.throws(() => container.attachmentService.store(user, 2, upload('empty.txt', '')), { name: 'InvalidInputError' });
  assert.throws(() => container.attachmentService.store(admin, 2, upload('a.txt', 'x')), { name: 'ForbiddenError' });
  assert.throws(() => container.attachmentService.open(42), { name: 'NotFoundError' });
});

test('removing an attachment deletes the file and tolerates a missing file', () => {
  const container = newContainer();
  const user = container.memberRepository.findByLoginId('user01');
  const first = container.attachmentService.store(user, 3, upload('a.txt', 'first'));
  const second = container.attachmentService.store(user, 3, upload('b.txt', 'second'));
  const firstPath = container.attachmentService.open(first.id).filePath;
  container.attachmentService.remove(user, first.id);
  assert.equal(fs.existsSync(firstPath), false);
  fs.unlinkSync(container.attachmentService.open(second.id).filePath);
  assert.throws(() => container.attachmentService.open(second.id), { name: 'NotFoundError' });
  assert.equal(container.attachmentService.remove(user, second.id).id, second.id);
});
