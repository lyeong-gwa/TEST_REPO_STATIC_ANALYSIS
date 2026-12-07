// 게시글 이벤트(신고, 구독 등) 기록
export class PostEvent {
  postId: number;
  type: string;

  constructor(postId: number, type: string) {
    this.postId = postId;
    this.type = type;
  }
}

export class ReportEvent extends PostEvent {
  reason: string;

  // [GoodCode][OOP-27] super() 를 먼저 호출
  constructor(postId: number, reason: string) {
    super(postId, 'REPORT');
    this.reason = reason;
  }
}

export function createReport(postId: number, reason: string): ReportEvent {
  // [GoodCode][API-20] new 로 호출
  return new ReportEvent(postId, reason);
}

export interface Subscriber {
  memberId: number;
  active: boolean;
}

interface SubscriberConstructor {
  new (memberId: number): Subscriber;
  (memberId: number): Subscriber;
}

// [GoodCode][API-21] 모든 호출을 new 로 통일한 생성자 함수
const Subscriber = function (this: Subscriber, memberId: number): void {
  this.memberId = memberId;
  this.active = true;
} as unknown as SubscriberConstructor;

export function subscribeAll(memberIds: number[]): Subscriber[] {
  const subscribers = [new Subscriber(0)];
  // [GoodCode][FUN-08] new 로 호출하여 생성된 객체를 사용
  subscribers.push(new Subscriber(memberIds[0]));
  return subscribers;
}

export function subscriberIds(subscribers: Subscriber[]): number[] {
  const ids: number[] = [];
  // [GoodCode][COL-15] length 미만(<)으로 비교
  for (var i = 0; i < subscribers.length; i++) {
    ids.push(subscribers[i].memberId);
  }
  return ids;
}

export function eventLabels(type: string): string[] {
  const labels: string[] = [];
  switch (type) {
    case 'COMMENT':
      labels.push('댓글');
      break;
    case 'REPORT':
      labels.push('신고');
    // [GoodCode][CTL-11] case 키워드로 수정 (앞 case 에서 이어지는 fall-through 는 기존 동작 그대로 유지)
    case 'LIKE':
      labels.push('좋아요');
      break;
    default:
      labels.push('기타');
  }
  return labels;
}
