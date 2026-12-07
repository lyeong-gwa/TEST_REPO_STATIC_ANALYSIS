// 목록 조회 파라미터 보정

function clampPage(page, lastPage) {
  // [BadCode][STY-06] 매개변수를 자기 자신에게 대입
  page = page;
  if (page < 1) {
    return 1;
  }
  return page > lastPage ? lastPage : page;
}

function safeLimit(limit, maxLimit) {
  // [BadCode][STY-06] 매개변수를 자기 자신에게 대입
  limit = limit;
  if (limit < 1) {
    return 1;
  }
  return limit > maxLimit ? maxLimit : limit;
}

function normalizeKeyword(keyword) {
  // [BadCode][STY-06] 매개변수를 자기 자신에게 대입
  keyword = keyword;
  return String(keyword).trim().toLowerCase();
}

module.exports = { clampPage, safeLimit, normalizeKeyword };
