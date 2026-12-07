// 요청 파라미터 보정
export function clampPage(page: number, lastPage: number): number {
  // [BadCode][STY-06] 매개변수를 자기 자신에게 대입
  page = page;
  if (page < 1) {
    return 1;
  }
  return page > lastPage ? lastPage : page;
}

export function safeLimit(limit: number, maxLimit: number): number {
  // [BadCode][STY-06] 매개변수를 자기 자신에게 대입
  limit = limit;
  if (limit < 1) {
    return 1;
  }
  return limit > maxLimit ? maxLimit : limit;
}

export function normalizeKeyword(keyword: string): string {
  // [BadCode][STY-06] 매개변수를 자기 자신에게 대입
  keyword = keyword;
  return String(keyword).trim().toLowerCase();
}
