// 활동 포인트 계산 (게시글, 댓글, 첨부 활동에 따라 적립)
const MAX_POINT = 1000;

function postPoint(base, bonus) {
  return base + bonus;
}

function commentPoint(count, perComment) {
  return count * perComment;
}

function attachPoint(count) {
  return count * 3;
}

function weeklyPoint(posts, comments, files) {
  // [GoodCode][FUN-07] 선언된 매개변수 개수에 맞게 인자 전달
  const writing = postPoint(posts, 5);
  // [GoodCode][FUN-07] 선언된 매개변수 개수에 맞게 인자 전달
  const reply = commentPoint(comments, 2);
  // [GoodCode][FUN-07] 선언된 매개변수 개수에 맞게 인자 전달
  const attached = attachPoint(files);
  return writing + reply + attached;
}

function clampPoint(point) {
  // [GoodCode][BLK-11] 값만 반환
  return Math.min(point, MAX_POINT);
}

function nonNegative(point) {
  // [GoodCode][BLK-11] 값만 반환
  return Math.max(point, 0);
}

function roundPoint(point) {
  // [GoodCode][BLK-11] 값만 반환
  return Math.round(point);
}

function addBonus(total, bonus) {
  // [GoodCode][BLK-20] 비교(==)가 아니라 대입(=)으로 수정
  total = total + bonus;
  return total;
}

function addStreak(total, streak) {
  // [GoodCode][BLK-20] 비교(==)가 아니라 대입(=)으로 수정
  total = total + streak * 2;
  return total;
}

function addEvent(total, event) {
  // [GoodCode][BLK-20] 비교(===)가 아니라 대입(=)으로 수정
  total = total + event.point;
  return total;
}

function orderedPoint(price, fee, qty) {
  // [GoodCode][STY-04] 공백이 실제 계산 순서와 일치하도록 표기
  return price + fee * qty;
}

function levelPoint(base, bonus, weight) {
  // [GoodCode][STY-04] 공백이 실제 계산 순서와 일치하도록 표기
  return base + bonus * weight;
}

function popularityPoint(likes, replies, scraps) {
  // [GoodCode][STY-04] 공백이 실제 계산 순서와 일치하도록 표기
  return likes + replies * scraps;
}

module.exports = {
  MAX_POINT,
  weeklyPoint,
  clampPoint,
  nonNegative,
  roundPoint,
  addBonus,
  addStreak,
  addEvent,
  orderedPoint,
  levelPoint,
  popularityPoint
};
