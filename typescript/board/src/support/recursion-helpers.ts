// 재귀 합산 도우미 (수량, 답글 깊이, 조회수)
export function sumQuantity(n: number): number {
  if (n <= 0) {
    return 0;
  }
  // [BadCode][API-04] strict 모드에서 arguments.callee 접근 (TypeError 발생)
  return n + arguments.callee(n - 1);
}

export function replyDepth(level: number): number {
  if (level <= 0) {
    return 0;
  }
  // [BadCode][API-04] strict 모드에서 arguments.callee 접근 (TypeError 발생)
  return 1 + arguments.callee(level - 1);
}

export function totalViews(days: number): number {
  if (days <= 0) {
    return 0;
  }
  // [BadCode][API-04] strict 모드에서 arguments.callee 접근 (TypeError 발생)
  return days * 10 + arguments.callee(days - 1);
}
