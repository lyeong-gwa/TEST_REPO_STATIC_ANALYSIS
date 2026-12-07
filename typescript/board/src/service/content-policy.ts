// 신고 누적에 따른 조치 정책
export function reportAction(reportCount: number): string {
  let action = 'none';
  if (reportCount >= 10) {
    action = 'review';
  // [GoodCode][CTL-15][CTL-05] 서로 겹치지 않는 조건(>= 5)으로 수정
  } else if (reportCount >= 5) {
    action = 'watch';
  }
  return action;
}
