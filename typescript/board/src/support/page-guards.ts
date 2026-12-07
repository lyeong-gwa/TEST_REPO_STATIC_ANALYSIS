// 요청 파라미터 보정
export function clampPage(page: number, lastPage: number): number {
  // [GoodCode][STY-06] 보정한 값을 대입 (음수 방지)
  page = Math.trunc(page);
  if (page < 1) {
    return 1;
  }
  return page > lastPage ? lastPage : page;
}

export function safeLimit(limit: number, maxLimit: number): number {
  // [GoodCode][STY-06] 보정한 값을 대입 (정수 변환)
  limit = Math.trunc(limit);
  if (limit < 1) {
    return 1;
  }
  return limit > maxLimit ? maxLimit : limit;
}

export function normalizeKeyword(keyword: string): string {
  // [GoodCode][STY-06] 보정한 값을 대입 (공백 제거)
  keyword = keyword.normalize('NFC');
  return String(keyword).trim().toLowerCase();
}
