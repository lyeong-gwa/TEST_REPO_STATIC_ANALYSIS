const test = require('node:test');
const assert = require('node:assert/strict');
const { escapeHtml, sanitize, containsScript } = require('../src/support/html-sanitizer');
const { toCsv } = require('../src/support/csv-writer');
const { highlight } = require('../src/support/keyword-highlighter');
const { formatDate, isExpired, lastNDays } = require('../src/support/date-utils');
const { extensionOf, isAllowedExtension, sanitizeName, storedNameFor } = require('../src/support/file-names');
const { hashPassword, verifyPassword } = require('../src/support/password-hasher');
const { loadConfig } = require('../src/config/env');

test('html helpers escape markup and detect scripts', () => {
  assert.equal(escapeHtml('<a href="x">'), '&lt;a href=&quot;x&quot;&gt;');
  assert.equal(sanitize('<b>굵게</b> & 보통'), '굵게 &amp; 보통');
  assert.equal(containsScript('안녕 <SCRIPT>alert(1)</SCRIPT>'), true);
  assert.equal(containsScript('평범한 글'), false);
});

test('csv writer quotes cells that need it', () => {
  const csv = toCsv([{ key: 'a', header: 'A' }, { key: 'b', header: 'B' }], [{ a: 'x,y', b: null }, { a: 'say "hi"', b: 3 }]);
  assert.equal(csv, 'A,B\n"x,y",\n"say ""hi""",3\n');
});

test('highlight wraps keyword matches after escaping', () => {
  assert.equal(highlight('Node <b>node</b>', 'node'), '<mark>Node</mark> &lt;b&gt;<mark>node</mark>&lt;/b&gt;');
  assert.equal(highlight('a<b', ''), 'a&lt;b');
});

test('date helpers work in UTC', () => {
  const now = Date.UTC(2026, 11, 5, 12, 0, 0);
  assert.equal(formatDate(now), '2026-12-05');
  assert.deepEqual(lastNDays(3, now), ['2026-12-03', '2026-12-04', '2026-12-05']);
  assert.equal(isExpired(now - 5000, 1000, now), true);
  assert.equal(isExpired(now - 500, 1000, now), false);
});

test('file name helpers keep only safe names and known extensions', () => {
  assert.equal(extensionOf('photo.JPG'), 'jpg');
  assert.equal(isAllowedExtension('report.pdf'), true);
  assert.equal(isAllowedExtension('run.exe'), false);
  assert.equal(sanitizeName('../../etc/passwd.txt'), 'passwd.txt');
  assert.match(storedNameFor('a.png'), /^[0-9a-f-]{36}\.png$/);
});

test('password hashes verify only the original password', () => {
  const stored = hashPassword('s3cret-pass');
  assert.equal(verifyPassword('s3cret-pass', stored), true);
  assert.equal(verifyPassword('other-pass', stored), false);
  assert.equal(verifyPassword('s3cret-pass', 'broken'), false);
});

test('loadConfig reads environment values and applies overrides', () => {
  const config = loadConfig({ PORT: '9090', BOARD_SEED: 'no', BOARD_BANNED_WORDS: '광고, 도박' }, { logLevel: 'silent' });
  assert.equal(config.port, 9090);
  assert.equal(config.seed, false);
  assert.deepEqual(config.bannedWords, ['광고', '도박']);
  assert.equal(config.logLevel, 'silent');
  assert.equal(loadConfig({ PORT: 'x' }).port, 8080);
});
