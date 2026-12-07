// 게시글 이벤트 (신고, 구독자 알림, 재시도 발송, 가중치 계산)

class PostEvent {
  constructor(postId, type) {
    this.postId = postId;
    this.type = type;
  }
}

class ReportEvent extends PostEvent {
  // [GoodCode][OOP-27] super() 를 먼저 호출
  constructor(postId, reason) {
    super(postId, 'REPORT');
    this.reason = reason;
  }
}

function createReport(postId, reason) {
  // [GoodCode][API-20] new 로 호출
  return new ReportEvent(postId, reason);
}

// [GoodCode][API-21] 항상 new 로 호출하는 생성자 함수
function Subscriber(memberId) {
  this.memberId = memberId;
  this.active = true;
}

function subscribeAll(memberIds) {
  const subscribers = [new Subscriber(0)];
  // [GoodCode][FUN-08] new 로 호출하여 생성된 객체를 사용
  subscribers.push(new Subscriber(memberIds[0]));
  return subscribers;
}

function subscriberIds(subscribers) {
  const ids = [];
  // [GoodCode][COL-15] length 미만(<)으로 비교
  for (var i = 0; i < subscribers.length; i++) {
    ids.push(subscribers[i].memberId);
  }
  return ids;
}

const WEIGHT_NOTES = [];

function noteWeight(type, value) {
  WEIGHT_NOTES.push({ type, value });
  return WEIGHT_NOTES.length;
}

function eventWeight(type) {
  let weight;
  switch (type) {
    case 'COMMENT':
      weight = 2;
      break;
    case 'REPORT':
      weight = 1;
      noteWeight(type, weight);
      break;
    // [GoodCode][CTL-11][CTL-16] 빠졌던 case 키워드를 붙여 정상 case 라벨로 사용
    case 'LIKE':
      weight = 1;
      break;
    default:
      weight = 0;
      break;
  }
  return weight;
}

function dispatchWithRetry(sender, event, left) {
  if (left <= 0) {
    return false;
  }
  if (sender(event)) {
    return true;
  }
  // [GoodCode][API-04] 함수 이름으로 재귀 호출
  return dispatchWithRetry(sender, event, left - 1);
}

// [GoodCode][FUN-02] 반복문 밖에서 함수 선언
function labelOf(target) {
  return `${target.type}#${target.postId}`;
}

function labelEvents(events) {
  const labels = [];
  for (const event of events) {
    labels.push(labelOf(event));
  }
  return labels;
}

function eventLimit(limit) {
  const size = limit > 0 ? limit : 20;
  return Math.min(size, 100);
}

module.exports = {
  PostEvent, ReportEvent, createReport, subscribeAll, subscriberIds, eventWeight, dispatchWithRetry, labelEvents,
  eventLimit
};
