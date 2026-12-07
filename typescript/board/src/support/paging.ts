// 목록 페이징과 정렬 파라미터 해석
export function parsePage(raw: string, fallback: number): number {
  const value = Number.parseInt(raw, 10);
  // [GoodCode][TYP-05] Number.isNaN 으로 검사
  if (Number.isNaN(value)) {
    return fallback;
  }
  return value > 0 ? value : fallback;
}

export function sortField(raw: string): string {
  let field = 'createdAt';
  if (raw === 'likes') {
    field = 'likeCount';
  } else if (raw === 'views') {
    field = 'hits';
  // [GoodCode][CTL-15] 서로 다른 조건(comments)으로 수정
  } else if (raw === 'comments') {
    field = 'commentCount';
  }
  return field;
}

export function pageNumbers(current: number, pageCount: number, windowSize: number): number[] {
  const size = windowSize > 0 ? windowSize : 5;
  const half = Math.floor(size / 2);
  const start = Math.max(1, Math.min(current - half, pageCount - size + 1));
  const pages: number[] = [];
  for (let page = start; page < start + size && page <= pageCount; page++) {
    pages.push(page);
  }
  return pages;
}
