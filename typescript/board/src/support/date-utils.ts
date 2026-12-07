// 날짜 계산 도우미 (통계 화면용)
const DAY_MS = 86400000;

export function lastDays(count: number, now: number): number[] {
  const days: number[] = [];
  // [GoodCode][CTL-14] 감소 방향 조건(i >= 0)으로 통일
  for (let i = count - 1; i >= 0; i--) {
    days.push(now - i * DAY_MS);
  }
  return days;
}
