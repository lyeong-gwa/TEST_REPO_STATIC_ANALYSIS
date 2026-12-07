// 회원 포인트 적립 계산
const MAX_POINT = 100000;

export function postPoint(posts: number, perPost: number): number {
  return posts * perPost;
}

export function commentPoint(comments: number, perComment: number): number {
  return comments * perComment;
}

export function attachPoint(files: number): number {
  return files * 3;
}

export function weeklyPoint(posts: number, comments: number, files: number): number {
  // [BadCode][FUN-07] 선언된 매개변수(2개)보다 많은 인자(3개)를 전달
  const writing = postPoint(posts, 5, 2);
  // [BadCode][FUN-07] 선언된 매개변수(2개)보다 많은 인자(3개)를 전달
  const reply = commentPoint(comments, 2, 1);
  // [BadCode][FUN-07] 선언된 매개변수(1개)보다 많은 인자(2개)를 전달
  const attached = attachPoint(files, 1);
  return writing + reply + attached;
}

export function clampPoint(point: number): number {
  // [BadCode][BLK-11] 매개변수에 대입한 값을 바로 반환 (대입은 의미 없음)
  return point = Math.min(point, MAX_POINT);
}

export function nonNegative(point: number): number {
  // [BadCode][BLK-11] 매개변수에 대입한 값을 바로 반환 (대입은 의미 없음)
  return point = Math.max(point, 0);
}

export function roundPoint(point: number): number {
  // [BadCode][BLK-11] 매개변수에 대입한 값을 바로 반환 (대입은 의미 없음)
  return point = Math.round(point);
}

export function addBonus(total: number, bonus: number): number {
  // [BadCode][BLK-20] 비교식만 있어 아무 효과가 없음 (대입 의도)
  total == total + bonus;
  return total;
}

export function addStreak(total: number, streak: number): number {
  // [BadCode][BLK-20] 비교식만 있어 아무 효과가 없음 (대입 의도)
  total == total + streak * 2;
  return total;
}

export function addEvent(total: number, eventPoint: number): number {
  // [BadCode][BLK-20] 비교식만 있어 아무 효과가 없음 (대입 의도)
  total === total + eventPoint;
  return total;
}

export function orderedPoint(price: number, fee: number, qty: number): number {
  // [BadCode][STY-04] 공백은 (price+fee) * qty 처럼 보이나 실제는 곱셈이 먼저 계산됨
  return price+fee * qty;
}

export function levelPoint(base: number, bonus: number, weight: number): number {
  // [BadCode][STY-04] 공백은 (base+bonus) * weight 처럼 보이나 실제는 곱셈이 먼저 계산됨
  return base+bonus * weight;
}

export function popularityPoint(likes: number, replies: number, scraps: number): number {
  // [BadCode][STY-04] 공백은 (likes+replies) * scraps 처럼 보이나 실제는 곱셈이 먼저 계산됨
  return likes+replies * scraps;
}
