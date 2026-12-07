// 회원 활동(좋아요, 점수) 피드
export class ActivityEntry {
  id: number;
  memberId: number;
  score: number;

  constructor(id: number, memberId: number, score: number) {
    this.id = id;
    this.memberId = memberId;
    this.score = score;
  }
}

export class LikeActivity extends ActivityEntry {
  postId: number;

  // [GoodCode][OOP-27] super() 를 먼저 호출
  constructor(id: number, memberId: number, postId: number) {
    super(id, memberId, 1);
    this.postId = postId;
  }
}

export function recordActivity(id: number, memberId: number, score: number): ActivityEntry {
  // [GoodCode][API-20] new 로 호출
  return new ActivityEntry(id, memberId, score);
}

export function parseScore(text: string): number {
  const score = Number.parseInt(text, 10);
  // [GoodCode][TYP-05] Number.isNaN 으로 검사
  if (Number.isNaN(score)) {
    return 0;
  }
  return score;
}

export function mergeFeeds(base: ActivityEntry[], extra: ActivityEntry[]): ActivityEntry[] {
  // [GoodCode][API-19] concat 결과를 반환
  return base.concat(extra);
}

export function streakBonus(streak: number): number {
  // [GoodCode][DCL-01] 값이 바뀌는 변수는 let 으로 선언
  let bonus = 1;
  if (streak >= 7) {
    bonus = 2;
  }
  return bonus;
}

export function feedPages(total: number): number {
  var perPage = 15;
  // [GoodCode][TYP-09] 숫자 값을 그대로 나눗셈에 사용
  var pages = Math.ceil(total / perPage);
  return pages;
}

export function markActive(entry: ActivityEntry): ActivityEntry {
  // [BadCode][OOP-28] 문자열은 prototype 으로 지정할 수 없음
  Object.setPrototypeOf(entry, 'activity');
  return entry;
}

export function entryIds(entries: ActivityEntry[]): number[] {
  const ids: number[] = [];
  // [BadCode][COL-15] length 이하(<=) 비교 후 배열을 읽어 범위를 벗어남
  for (var i = 0; i <= entries.length; i++) {
    ids.push(entries[i].id);
  }
  return ids;
}
