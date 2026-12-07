// 신고 누적에 따른 조치 정책
export function reportAction(reportCount: number): string {
  let action = 'none';
  if (reportCount >= 10) {
    action = 'review';
  // [GoodCode][CTL-15][CTL-05] 도달할 수 없는 중복 분기를 삭제
  }
  return action;
}
