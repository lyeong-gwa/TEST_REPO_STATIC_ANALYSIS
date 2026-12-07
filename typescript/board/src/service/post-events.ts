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

  // [BadCode][OOP-27] super() 호출 전에 this 사용
  constructor(postId: number, reason: string) {
    this.reason = reason;
    super(postId, 'REPORT');
  }
}

export function createReport(postId: number, reason: string): ReportEvent {
  // [BadCode][API-20] class 생성자를 new 없이 호출
  return ReportEvent(postId, reason);
}

export interface Subscriber {
  memberId: number;
  active: boolean;
}

interface SubscriberConstructor {
  new (memberId: number): Subscriber;
  (memberId: number): Subscriber;
}

// [BadCode][API-21] new 로 호출하는 곳과 일반 호출하는 곳이 섞인 생성자 함수
const Subscriber = function (this: Subscriber, memberId: number): void {
  this.memberId = memberId;
  this.active = true;
} as unknown as SubscriberConstructor;

export function subscribeAll(memberIds: number[]): Subscriber[] {
  const subscribers = [new Subscriber(0)];
  // [BadCode][FUN-08] 반환값이 없는 생성자 함수의 결과를 일반 호출로 사용
  subscribers.push(Subscriber(memberIds[0]));
  return subscribers;
}

export function subscriberIds(subscribers: Subscriber[]): number[] {
  const ids: number[] = [];
  // [BadCode][COL-15] length 이하(<=) 비교 후 배열을 읽어 범위를 벗어남
  for (var i = 0; i <= subscribers.length; i++) {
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
    // [BadCode][CTL-11] case 키워드가 빠진 LIKE 는 일반 레이블 (REPORT 에서 흘러내림)
    LIKE:
      labels.push('좋아요');
      break;
    default:
      labels.push('기타');
  }
  return labels;
}
