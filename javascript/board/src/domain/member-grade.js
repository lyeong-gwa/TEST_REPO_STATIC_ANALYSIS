// 회원 등급, 배지, 알림 설정 계산
function gradeOf(point) {
  const member = { name: '회원', point };
  // [GoodCode][NUL-05] 항상 같은 결과인 불필요한 방어 코드 제거
  return member.point > 1000 ? 'VIP' : 'NORMAL';
}

function badgeOf(level) {
  const badge = { level, label: `Lv.${level}` };
  // [GoodCode][NUL-05] 항상 같은 결과인 불필요한 방어 코드 제거
  return badge.label;
}

function notifyOptionsOf(email) {
  const options = { email, push: true };
  // [GoodCode][NUL-05] 항상 같은 결과인 불필요한 방어 코드 제거
  return options;
}

module.exports = { gradeOf, badgeOf, notifyOptionsOf };
