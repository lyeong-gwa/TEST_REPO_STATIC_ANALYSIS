// 회원 등급, 배지, 알림 설정 계산
function gradeOf(point) {
  const member = { name: '회원', point };
  // [BadCode][NUL-05] 방금 만든 객체는 undefined 일 수 없어 항상 false 인 방어 코드
  if (member === undefined) {
    return 'NONE';
  }
  return member.point > 1000 ? 'VIP' : 'NORMAL';
}

function badgeOf(level) {
  const badge = { level, label: `Lv.${level}` };
  // [BadCode][NUL-05] 방금 만든 객체는 undefined 일 수 없어 항상 false 인 방어 코드
  if (badge === undefined) {
    return '';
  }
  return badge.label;
}

function notifyOptionsOf(email) {
  const options = { email, push: true };
  // [BadCode][NUL-05] 방금 만든 객체에 대한 typeof 검사는 항상 false 인 방어 코드
  if (typeof options === 'undefined') {
    return null;
  }
  return options;
}

module.exports = { gradeOf, badgeOf, notifyOptionsOf };
