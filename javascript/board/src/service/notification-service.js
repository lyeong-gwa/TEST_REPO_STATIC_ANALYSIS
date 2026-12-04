const { Notification, NotificationType } = require('../domain/entities');
const logger = require('../support/logger');
const { InvalidInputError, NotFoundError } = require('./errors');

const PLACEHOLDER = /\{\s*(\w+)\s*\}/g;
const DELIVERY_ATTEMPTS = 3;

function templateFor(type) {
  let template;
  // [GoodCode][CTL-03] 알 수 없는 유형은 마지막 default 에서 처리
  switch (type) {
    case NotificationType.COMMENT:
      template = '{nickname}님이 "{title}" 글에 댓글을 남겼습니다.';
      break;
    case NotificationType.REPLY:
      template = '{nickname}님이 "{title}" 글의 회원님 댓글에 답글을 남겼습니다.';
      break;
    case NotificationType.LIKE:
      template = '{nickname}님이 "{title}" 글을 추천했습니다.';
      break;
    case NotificationType.NOTICE:
      template = '새 공지: {title}';
      break;
    default:
      template = '{message}';
      break;
  }
  return template;
}

function channelFor(type) {
  switch (type) {
    case NotificationType.NOTICE:
      return 'broadcast';
    case NotificationType.LIKE:
      return 'digest';
    // [GoodCode][CTL-15] 앞에서 검사하지 않은 case 값만 사용
    case NotificationType.REPLY:
      return 'inbox';
    default:
      return 'inbox';
  }
}

function render(template, vars) {
  // [GoodCode][FUN-01] 콜백 매개변수 이름을 모두 다르게 지정
  return template.replace(PLACEHOLDER, (placeholder, name) => {
    if (Object.hasOwn(vars, name)) {
      return String(vars[name]);
    }
    return placeholder;
  });
}

function deliverWithRetry(sender, notification, attemptsLeft) {
  try {
    sender(notification);
    return true;
  } catch (error) {
    logger.warn('notification delivery failed', { id: notification.id, reason: error.message, attemptsLeft });
    if (attemptsLeft <= 1) {
      return false;
    }
    // [GoodCode][API-04] arguments.callee 대신 함수 이름으로 재귀 호출
    return deliverWithRetry(sender, notification, attemptsLeft - 1);
  }
}

/**
 * 회원 알림함과 외부 웹훅 발송.
 */
class NotificationService {
  constructor(notificationRepository) {
    this.notifications = notificationRepository;
    this.webhooks = [];
    this.sender = null;
  }

  useSender(sender) {
    this.sender = sender;
  }

  notify(memberId, type, vars) {
    const notification = this.notifications.insert(new Notification({
      memberId,
      type,
      channel: channelFor(type),
      message: render(templateFor(type), vars || {})
    }));
    if (this.sender) {
      notification.delivered = deliverWithRetry(this.sender, notification, DELIVERY_ATTEMPTS);
    }
    return notification;
  }

  listFor(memberId, unreadOnly) {
    const all = this.notifications.findByMember(memberId);
    if (unreadOnly) {
      return all.filter(notification => !notification.read);
    }
    return all;
  }

  markRead(memberId, id) {
    const notification = this.notifications.findById(id);
    if (!notification || notification.memberId !== memberId) {
      throw new NotFoundError('알림');
    }
    notification.read = true;
    this.notifications.save(notification);
    return notification;
  }

  registerWebhook(url) {
    let parsed;
    try {
      // [GoodCode][OOP-15] 생성한 URL 객체를 변수에 담아 사용
      parsed = new URL(String(url));
    } catch (error) {
      throw new InvalidInputError(`웹훅 주소가 올바르지 않습니다: ${error.message}`);
    }
    this.webhooks.push(parsed.href);
    return this.webhooks.slice();
  }
}

module.exports = { NotificationService, render, templateFor, channelFor };
