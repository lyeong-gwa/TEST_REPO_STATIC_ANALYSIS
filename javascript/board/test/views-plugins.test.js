const test = require('node:test');
const assert = require('node:assert/strict');
const { loadView, renderView, VIEW_NAMES } = require('../src/web/views/view-loader');
const { renderAttachmentRows, renderCommentItems, renderTagLinks } = require('../src/web/views/render-lists');
const { pluginNames, runPlugin } = require('../src/plugins');
const patterns = require('../src/support/input-patterns');

test('views load and fill placeholders', () => {
  for (const name of VIEW_NAMES) {
    assert.ok(loadView(name).includes('<html'));
  }
  assert.ok(renderView('post-form', { title: '제목', body: '본문' }).includes('value="제목"'));
  assert.ok(renderView('search-form', { keyword: 'node' }).includes('value="node"'));
  assert.throws(() => loadView('missing'), /unknown view/);
});

test('list fragments are empty for empty lists', () => {
  assert.equal(renderAttachmentRows([]), '');
  assert.equal(renderCommentItems([]), '');
  assert.equal(renderTagLinks([]), '');
});

test('plugin registry lists the registered plugins', () => {
  assert.deepEqual(pluginNames(), ['hitCounter', 'spamFilter', 'postSlug']);
  assert.throws(() => runPlugin('missing', {}), /unknown plugin/);
});

test('input patterns accept valid input', () => {
  assert.equal(patterns.isNumericPostId('123'), true);
  assert.equal(patterns.isSortKey('created_at'), true);
  assert.equal(patterns.isSearchKeyword('node'), true);
  assert.equal(patterns.hasRepeatedChar('aab'), true);
  assert.equal(patterns.hasRepeatedDigit('1123'), true);
  assert.equal(patterns.hasDoubleSpace('a  b'), true);
  assert.equal(patterns.isAllowedNickname('kim'), true);
  assert.equal(patterns.isPublicPath('/posts/1'), true);
  assert.equal(patterns.isSafeTagName('news'), true);
  assert.equal(patterns.isSafeFileName('report_01'), true);
  assert.equal(patterns.isEmailLike('a@b.com'), true);
  assert.equal(patterns.isTagToken('#java'), true);
  assert.equal(patterns.extractComment('# 공지'), true);
  assert.equal(patterns.isHashOnly('#'), true);
});

test('input patterns reject invalid input', () => {
  assert.equal(patterns.isAllowedNickname('admin'), false);
  assert.equal(patterns.isPublicPath('/private/x'), false);
  assert.equal(patterns.isHashOnly('abc'), false);
  assert.equal(patterns.hasQuotedPart('abc'), false);
  assert.equal(patterns.hasDuplicatedWord('a b'), false);
  assert.equal(patterns.hasRepeatedLine('a\nb'), false);
  assert.equal(patterns.hasEchoedTag('<b>x'), false);
  assert.equal(patterns.isAdminPath('/user/list'), false);
  assert.equal(patterns.isPostDetailPath('/x'), false);
  assert.equal(patterns.startsWithNotice('일반'), false);
  assert.equal(patterns.isPdfAttachment('a.txt'), false);
  assert.equal(patterns.isImageAttachment('a.txt'), false);
  assert.equal(patterns.endsWithQuestion('abc'), false);
});
