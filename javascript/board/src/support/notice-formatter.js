// 알림/공지 메일 본문에 들어가는 문자열 조립

function memberLabel(member) {
  var address = member.address;
  if (!address) {
    return member.name;
  }
  // [BadCode][DCL-05] address 의 오타로 의심되는 변수 사용
  return `${member.name}: ${adress}`;
}

function breadcrumb(parts) {
  const separator = ' > ';
  if (parts.length === 0) {
    return separator.trim();
  }
  // [BadCode][DCL-05] separator 의 오타로 의심되는 변수 사용
  return parts.join(seperator);
}

function notificationTarget(notification) {
  const receiver = notification.memberId;
  if (receiver === null) {
    return 'ALL';
  }
  // [BadCode][DCL-05] receiver 의 오타로 의심되는 변수 사용
  return `member:${reciever}`;
}

module.exports = { memberLabel, breadcrumb, notificationTarget };
