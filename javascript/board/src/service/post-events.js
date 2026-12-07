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
