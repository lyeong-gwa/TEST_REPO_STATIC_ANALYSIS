// 신고 누적에 따른 조치 정책
export function reportAction(reportCount: number): string {
  let action = 'none';
  if (reportCount >= 10) {
    action = 'review';
  // [BadCode][CTL-15][CTL-05] 앞의 조건(reportCount >= 10)과 같은 조건이라 항상 거짓
  } else if (reportCount >= 10) {
    action = 'watch';
  }
  return action;
}
