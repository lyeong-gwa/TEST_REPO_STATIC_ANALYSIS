const test = require('node:test');
const assert = require('node:assert/strict');
const { isBlank, normalizeWhitespace, truncate, countOccurrences, splitTags } = require('../src/support/text-utils');

test('isBlank treats null, undefined and whitespace as blank', () => {
  assert.equal(isBlank(null), true);
  assert.equal(isBlank(undefined), true);
  assert.equal(isBlank('   '), true);
  assert.equal(isBlank(' a '), false);
});

test('normalizeWhitespace collapses runs of spaces', () => {
  assert.equal(normalizeWhitespace('  안녕   하세요 \n 반갑습니다 '), '안녕 하세요 반갑습니다');
});

test('truncate keeps short text and cuts long text with an ellipsis', () => {
  assert.equal(truncate('짧은 글', 10), '짧은 글');
  assert.equal(truncate('가나다라마바사', 4), '가나다…');
  assert.equal(truncate('', 4), '');
});

test('countOccurrences counts non-overlapping matches', () => {
  assert.equal(countOccurrences('node node express node', 'node'), 3);
  assert.equal(countOccurrences('express', 'node'), 0);
  assert.equal(countOccurrences('', 'node'), 0);
});

test('splitTags lowercases, trims and removes duplicates', () => {
  assert.deepEqual(splitTags(' Node, express ,node,, '), ['node', 'express']);
  assert.deepEqual(splitTags(null), []);
});
