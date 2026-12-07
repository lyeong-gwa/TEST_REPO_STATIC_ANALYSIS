import { test } from 'node:test';
import assert from 'node:assert/strict';
import * as p from '../src/support/input-patterns';

test('patterns accept ordinary input', () => {
  assert.equal(p.isNumericPostId('123'), true);
  assert.equal(p.isSortKey('created_at'), true);
  assert.equal(p.isSearchKeyword('안녕'), true);
  assert.equal(p.hasRepeatedChar('aab'), true);
  assert.equal(p.hasRepeatedDigit('1123'), true);
  assert.equal(p.hasDoubleSpace('a  b'), true);
  assert.equal(p.isAllowedNickname('kim'), true);
  assert.equal(p.isPublicPath('/posts/1'), true);
  assert.equal(p.isSafeTagName('div'), true);
  assert.equal(p.isSafeFileName('report_01'), true);
  assert.equal(p.isEmailLike('a@b.com'), true);
  assert.equal(p.isTagToken('#공지'), true);
  assert.equal(p.extractComment('# 공지'), true);
  assert.equal(p.isHashOnly('#'), true);
  assert.equal(p.hasQuotedPart('""'), true);
});

test('patterns reject ordinary input', () => {
  assert.equal(p.hasDuplicatedWord('hello world'), false);
  assert.equal(p.hasRepeatedLine('a\nb'), false);
  assert.equal(p.hasEchoedTag('<b>x</i>'), false);
  assert.equal(p.isAdminPath('/posts/1'), false);
  assert.equal(p.isPostDetailPath('/members/1'), false);
  assert.equal(p.startsWithNotice('hello'), false);
  assert.equal(p.isPdfAttachment('a.png'), false);
  assert.equal(p.isImageAttachment('a.pdf'), false);
  assert.equal(p.endsWithQuestion('hello'), false);
});
