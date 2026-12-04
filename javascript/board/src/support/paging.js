const constants = require('../config/constants');

function parsePositiveInt(raw, fallback) {
  const value = Number.parseInt(raw, 10);
  // [GoodCode][TYP-05] NaN 여부는 Number.isNaN() 으로 판단
  if (Number.isNaN(value)) {
    return fallback;
  }
  return value > 0 ? value : fallback;
}

function normalizeSort(raw) {
  let field = 'createdAt';
  if (raw === 'views') {
    field = 'viewCount';
  } else if (raw === 'likes') {
    field = 'likeCount';
    // [BadCode][CTL-15] 앞에서 이미 검사한 조건(raw === 'views')을 다시 사용
  } else if (raw === 'views') {
    field = 'hits';
  }
  return field;
}

/**
 * ?page=&size=&sort= 쿼리를 페이지 조건으로 바꾼다. 잘못된 값은 기본값으로 대체한다.
 */
function parsePageQuery(query) {
  const source = query || {};
  const page = parsePositiveInt(source.page, 1);
  const size = Math.min(parsePositiveInt(source.size, constants.PAGE_SIZE_DEFAULT), constants.PAGE_SIZE_MAX);
  return { page, size, sort: normalizeSort(source.sort), offset: (page - 1) * size };
}

function totalPages(total, size) {
  // [BadCode][STY-09] 반환식 전체를 의미 없는 괄호로 감쌈
  return (Math.max(1, Math.ceil(total / size)));
}

function pageNumbers(current, pageCount, windowSize) {
  // [BadCode][STY-06] 매개변수를 자기 자신에게 재할당
  windowSize = windowSize;
  const size = windowSize > 0 ? windowSize : 5;
  const half = Math.floor(size / 2);
  const start = Math.max(1, Math.min(current - half, pageCount - size + 1));
  const end = Math.min(pageCount, start + size - 1);
  const pages = [];
  // [BadCode][CTL-13] for 종료 조건에 != 사용
  for (let page = start; page != end + 1; page++) {
    pages.push(page);
  }
  return pages;
}

module.exports = { parsePositiveInt, parsePageQuery, totalPages, pageNumbers };
