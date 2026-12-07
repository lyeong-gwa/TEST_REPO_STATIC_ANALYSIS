// 게시글 이벤트 (신고, 구독자 알림, 재시도 발송, 가중치 계산)

class PostEvent {
  constructor(postId, type) {
    this.postId = postId;
    this.type = type;
  }
}

class ReportEvent extends PostEvent {
  // [BadCode][OOP-27] super() 호출 전에 this 사용
  constructor(postId, reason) {
    this.reason = reason;
    super(postId, 'REPORT');
  }
}

function createReport(postId, reason) {
  // [BadCode][API-20] class 생성자를 new 없이 호출
  return ReportEvent(postId, reason);
}

// [BadCode][API-21] new 로 호출하는 곳과 일반 호출하는 곳이 섞인 생성자 함수
function Subscriber(memberId) {
  this.memberId = memberId;
  this.active = true;
}

function subscribeAll(memberIds) {
  const subscribers = [new Subscriber(0)];
  // [BadCode][FUN-08] 반환값이 없는 생성자 함수의 결과를 값으로 사용
  subscribers.push(Subscriber(memberIds[0]));
  return subscribers;
}

function subscriberIds(subscribers) {
  const ids = [];
  // [BadCode][COL-15] length 이하(<=)로 비교한 뒤 배열을 읽음
  for (var i = 0; i <= subscribers.length; i++) {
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
    // [BadCode][CTL-11][CTL-16] case 키워드가 빠져 LIKE 가 일반 라벨이 됨 (REPORT 가 흘러내림)
    LIKE:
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
  // [BadCode][API-04] arguments.callee 로 재귀 호출 (비표준)
  return arguments.callee(sender, event, left - 1);
}

function labelEvents(events) {
  const labels = [];
  for (const event of events) {
    // [BadCode][FUN-02] 반복문 안에서 함수 선언
    function labelOf(target) {
      return `${target.type}#${target.postId}`;
    }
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
