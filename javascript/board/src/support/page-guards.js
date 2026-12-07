// 목록 조회 파라미터 보정

function clampPage(page, lastPage) {
  // [GoodCode][STY-06] page 자기 대입 제거
  if (page < 1) {
    return 1;
  }
  return page > lastPage ? lastPage : page;
}

function safeLimit(limit, maxLimit) {
  // [GoodCode][STY-06] limit 자기 대입 제거
  if (limit < 1) {
    return 1;
  }
  return limit > maxLimit ? maxLimit : limit;
}

function normalizeKeyword(keyword) {
  // [GoodCode][STY-06] keyword 자기 대입 제거
  return String(keyword).trim().toLowerCase();
}

module.exports = { clampPage, safeLimit, normalizeKeyword };
