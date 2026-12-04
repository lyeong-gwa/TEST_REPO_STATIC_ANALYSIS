// 문자열 처리 공통 함수

function isBlank(value) {
  // [GoodCode][STY-11] undefined 를 지역 변수로 재정의하지 않고 typeof 로 검사
  if (value === null || typeof value === 'undefined') {
    return true;
  }
  return String(value).trim().length === 0;
}

function normalizeWhitespace(text) {
  return String(text).replace(/\s+/g, ' ').trim();
}

function truncate(text, maxLength) {
  if (isBlank(text)) {
    return '';
  }
  const chars = Array.from(text);
  if (chars.length <= maxLength) {
    // [BadCode][STY-09] 반환값을 의미 없는 괄호로 감쌈
    return (text);
  }
  return `${chars.slice(0, maxLength - 1).join('')}…`;
}

function countOccurrences(text, keyword) {
  if (isBlank(text) || isBlank(keyword)) {
    return 0;
  }
  let count;
  let pos = text.indexOf(keyword);
  // [BadCode][CTL-12] 종료 조건 변수(pos)와 증감 변수(count)가 다름
  for (count = 0; pos >= 0; count++) {
    pos = text.indexOf(keyword, pos + keyword.length);
  }
  return count;
}

function splitTags(raw) {
  if (isBlank(raw)) {
    return [];
  }
  const seen = new Set();
  for (const part of String(raw).split(',')) {
    const tag = part.trim().toLowerCase();
    if (tag.length > 0) {
      seen.add(tag);
    }
  }
  return Array.from(seen);
}

module.exports = { isBlank, normalizeWhitespace, truncate, countOccurrences, splitTags };
