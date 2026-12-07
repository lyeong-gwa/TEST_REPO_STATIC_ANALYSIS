// 회원 등급 / 배지 / 알림 옵션 계산
export function gradeOf(point: number): string {
  const member = { name: '회원', point };
  // [GoodCode][NUL-05] 항상 거짓인 불필요한 방어 코드를 제거
  // 방금 생성한 객체이므로 undefined 검사는 필요 없다
  return member.point > 1000 ? 'VIP' : 'NORMAL';
}

export function badgeLabel(level: number): string {
  const badge = { level, label: `Lv.${level}` };
  // [GoodCode][NUL-05] 항상 거짓인 불필요한 방어 코드를 제거
  // 방금 생성한 객체이므로 undefined 검사는 필요 없다
  return badge.label;
}

export function notifyOptions(email: string): { email: string; push: boolean } | null {
  const options = { email, push: true };
  // [GoodCode][NUL-05] 항상 거짓인 불필요한 방어 코드를 제거
  // 방금 생성한 객체이므로 typeof 검사는 필요 없다
  return options;
}
