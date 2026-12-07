// 회원 활동 피드 (활동 기록, 점수 계산, 목록 정리)

class ActivityEntry {
  constructor(id, memberId, score) {
    this.id = id;
    this.memberId = memberId;
    this.score = score;
  }
}

class LikeActivity extends ActivityEntry {
  // [GoodCode][OOP-27] super() 를 먼저 호출
  constructor(id, memberId, postId) {
    super(id, memberId, 1);
    this.postId = postId;
  }
}

function recordActivity(id, memberId, score) {