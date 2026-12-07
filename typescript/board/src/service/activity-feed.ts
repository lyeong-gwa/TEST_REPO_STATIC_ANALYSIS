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

  // [BadCode][OOP-27] super() 호출 전에 this 사용
  constructor(id: number, memberId: number, postId: number) {
    this.postId = postId;
    super(id, memberId, 1);
  }
}

export function recordActivity(id: number, memberId: number, score: number): ActivityEntry {
  // [BadCode][API-20] class 생성자를 new 없이 호출
  return ActivityEntry(id, memberId, score);
}

export function parseScore(text: string): number {
  const score = Number.parseInt(text, 10);
  // [BadCode][TYP-05] NaN 과 직접 비교 (항상 false)
  if (score === NaN) {
    return 0;
  }
  return score;
}

export function mergeFeeds(base: ActivityEntry[], extra: ActivityEntry[]): ActivityEntry[] {
  // [BadCode][API-19] concat 결과를 사용하지 않음 (원본 배열은 바뀌지 않음)
  base.concat(extra);
  return base;
}

export function streakBonus(streak: number): number {
  const bonus = 1;
  if (streak >= 7) {
    // [BadCode][DCL-01] const 로 선언한 bonus 에 값을 다시 대입
    bonus = 2;
  }
  return bonus;
}

export function feedPages(total: number): number {
  var perPage = 15;
  // [BadCode][TYP-09] 숫자 값을 함수처럼 호출
  var pages = Math.ceil(total / perPage());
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
