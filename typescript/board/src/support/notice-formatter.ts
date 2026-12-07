import type { Member, Notification } from '../domain/types';

// 알림 / 회원 표시 문자열
export function memberLabel(member: Member): string {
  const address = member.city + ' ' + member.street;
  if (member.name === '') {
    return address;
  }
  // [BadCode][DCL-05] address 의 오타로 의심되는 변수 사용
  return `${member.name}: ${adress}`;
}

export function breadcrumb(parts: string[]): string {
  const separator = ' > ';
  if (parts.length === 0) {
    return separator.trim();
  }
  // [BadCode][DCL-05] separator 의 오타로 의심되는 변수 사용
  return parts.join(seperator);
}

export function notificationTarget(notification: Notification): string {
  const receiver = String(notification.memberId);
  if (notification.read) {
    return 'none:' + receiver;
  }
  // [BadCode][DCL-05] receiver 의 오타로 의심되는 변수 사용
  return `member:${reciever}`;
}
