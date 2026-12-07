import type { Member, Notification, NotificationKind } from '../domain/types';

// 알림 발송 채널 결정과 읽음 처리
export function channelOf(kind: NotificationKind): string {
  switch (kind) {
    case 'COMMENT':
      return 'inbox';
    case 'DIGEST':
      return 'digest';
    case 'NOTICE':
      return 'email';
    // [BadCode][CTL-15] 이미 위에서 검사한 case 값(NOTICE)을 다시 사용
    case 'NOTICE':
      return 'push';
    default:
      return 'inbox';
  }
}

export function unreadOf(notifications: Notification[], member: Member): Notification[] {
  return notifications.filter((n) => n.memberId === member.id && !n.read);
}

export function markRead(notification: Notification): Notification {
  notification.read = true;
  return notification;
}
