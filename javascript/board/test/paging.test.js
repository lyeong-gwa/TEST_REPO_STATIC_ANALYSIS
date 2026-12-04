const test = require('node:test');
const assert = require('node:assert/strict');
const { parsePositiveInt, parsePageQuery, totalPages, pageNumbers } = require('../src/support/paging');

test('invalid page parameters fall back to defaults', () => {
  const query = parsePageQuery({ page: 'abc', size: '-5' });
  assert.equal(query.page, 1);
  assert.equal(query.size, 20);
  assert.equal(query.offset, 0);
  assert.equal(query.sort, 'createdAt');
});

test('page size is capped and offset is computed', () => {
  const query = parsePageQuery({ page: '3', size: '500', sort: 'views' });
  assert.equal(query.size, 100);
  assert.equal(query.offset, 200);
  assert.equal(query.sort, 'viewCount');
  assert.equal(parsePageQuery({ sort: 'likes' }).sort, 'likeCount');
});

test('parsePositiveInt rejects zero, negatives and garbage', () => {
  assert.equal(parsePositiveInt('7', 1), 7);
  assert.equal(parsePositiveInt('0', 1), 1);
  assert.equal(parsePositiveInt('x', 9), 9);
});

test('totalPages is at least one', () => {
  assert.equal(totalPages(0, 20), 1);
  assert.equal(totalPages(41, 20), 3);
});

test('pageNumbers returns a window around the current page', () => {
  assert.deepEqual(pageNumbers(1, 3, 5), [1, 2, 3]);
  assert.deepEqual(pageNumbers(10, 20, 5), [8, 9, 10, 11, 12]);
  assert.deepEqual(pageNumbers(20, 20, 0), [16, 17, 18, 19, 20]);
});
