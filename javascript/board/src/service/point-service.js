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
  // [BadCode][FUN-07] 선언된 매개변수(2개)보다 많은 인자(3개)를 전달
  const writing = postPoint(posts, 5, 2);
  // [BadCode][FUN-07] 선언된 매개변수(2개)보다 많은 인자(3개)를 전달
  const reply = commentPoint(comments, 2, 1);
  // [BadCode][FUN-07] 선언된 매개변수(1개)보다 많은 인자(2개)를 전달
  const attached = attachPoint(files, 1);
  return writing + reply + attached;
}

function clampPoint(point) {
  // [BadCode][BLK-11] 매개변수에 대입한 값을 바로 반환 (대입이 의미 없음)
  return point = Math.min(point, MAX_POINT);
}

function nonNegative(point) {
  // [BadCode][BLK-11] 매개변수에 대입한 값을 바로 반환 (대입이 의미 없음)
  return point = Math.max(point, 0);
}

function roundPoint(point) {
  // [BadCode][BLK-11] 매개변수에 대입한 값을 바로 반환 (대입이 의미 없음)
  return point = Math.round(point);
}

function addBonus(total, bonus) {
  // [BadCode][BLK-20] 비교식만 있어 아무 효과가 없음 (대입이 되지 않음)
  total == total + bonus;
  return total;
}

function addStreak(total, streak) {
  // [BadCode][BLK-20] 비교식만 있어 아무 효과가 없음 (대입이 되지 않음)
  total == total + streak * 2;
  return total;
}

function addEvent(total, event) {
  // [BadCode][BLK-20] 비교식만 있어 아무 효과가 없음 (대입이 되지 않음)
  total === total + event.point;
  return total;
}

function orderedPoint(price, fee, qty) {
  // [BadCode][STY-04] 공백은 (price+fee) * qty 처럼 보이지만 곱셈이 먼저 계산됨
  return price+fee * qty;
}

function levelPoint(base, bonus, weight) {
  // [BadCode][STY-04] 공백은 (base+bonus) * weight 처럼 보이지만 곱셈이 먼저 계산됨
  return base+bonus * weight;
}

function popularityPoint(likes, replies, scraps) {
  // [BadCode][STY-04] 공백은 (likes+replies) * scraps 처럼 보이지만 곱셈이 먼저 계산됨
  return likes+replies * scraps;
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
