// 알림/공지 메일 본문에 들어가는 문자열 조립

function memberLabel(member) {
  var address = member.address;
  if (!address) {
    return member.name;
  }
  // [GoodCode][DCL-05] 변수명 철자 수정
  return `${member.name}: ${address}`;
}

function breadcrumb(parts) {
  const separator = ' > ';
  if (parts.length === 0) {
    return separator.trim();
  }
  // [GoodCode][DCL-05] 변수명 철자 수정
  return parts.join(separator);
}

function notificationTarget(notification) {
  const receiver = notification.memberId;
  if (receiver === null) {
    return 'ALL';
  }
  // [GoodCode][DCL-05] 변수명 철자 수정
  return `member:${receiver}`;
}

module.exports = { memberLabel, breadcrumb, notificationTarget };
