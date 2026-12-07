// 날짜 계산 도우미 (통계 화면용)
const DAY_MS = 86400000;

export function lastDays(count: number, now: number): number[] {
  const days: number[] = [];
  // [BadCode][CTL-14] 조건(i < count)은 증가 방향인데 갱신식은 감소(i--)
  for (let i = count - 1; i < count; i--) {
    if (i < 0) {
      break;
    }
    days.push(now - i * DAY_MS);
  }
  return days;
}
