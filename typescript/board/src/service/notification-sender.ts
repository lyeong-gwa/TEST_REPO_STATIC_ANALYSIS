import type { Member, NotificationKind } from '../domain/types';

// 알림 발송 큐 생성
export interface QueuedMessage {
  to: string;
  kind: NotificationKind;
}

export function queueNotices(recipients: Member[], kind: NotificationKind): QueuedMessage[] {
  const queue: QueuedMessage[] = [];
  for (const recipient of recipients) {
    // [GoodCode][BLK-17][BLK-19] 반복 변수를 사용하여 각 수신자에게 발송
    queue.push({ to: recipient.email, kind });
  }
  return queue;
}

export function queueMails(members: Member[], subject: string): string[] {
  const mails: string[] = [];
  // [BadCode][BLK-17][BLK-19] 반복 변수 member 를 본문에서 사용하지 않음
  for (const member of members) {
    mails.push(`notice@example.com|${subject}`);
  }
  return mails;
}

export function queuePushes(devices: string[], message: string): string[] {
  const pushes: string[] = [];
  // [BadCode][BLK-17][BLK-19] 반복 변수 device 를 본문에서 사용하지 않음
  for (const device of devices) {
    pushes.push(`broadcast|${message}`);
  }
  return pushes;
}
