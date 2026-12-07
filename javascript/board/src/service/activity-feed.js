// 회원 활동 피드 (활동 기록, 점수 계산, 목록 정리)

class ActivityEntry {
  constructor(id, memberId, score) {
    this.id = id;
    this.memberId = memberId;
    this.score = score;
  }
}

class LikeActivity extends ActivityEntry {
  // [BadCode][OOP-27] super() 호출 전에 this 사용
  constructor(id, memberId, postId) {
    this.postId = postId;
    super(id, memberId, 1);
  }
}

function recordActivity(id, memberId, score) {
  // [BadCode][API-20] class 생성자를 new 없이 호출
  return ActivityEntry(id, memberId, score);
}

function parseScore(text) {
  const score = Number.parseInt(text, 10);
  // [BadCode][TYP-05] NaN 과 직접 비교 (항상 false)
  if (score === NaN) {
    return 0;
  }
  return score;
}

function totalScore(entries) {
  // [BadCode][STY-11][VAR-05] 지역 변수명으로 arguments 사용 (함수 인자 객체를 가림)
  var arguments = entries.map(entry => entry.score);
  var total = 0;
  for (var i = 0; i < arguments.length; i++) {
    total += arguments[i];
  }
  return total;
}

function sumScores(entries) {
  var sum = 0, index = 0;
  for (index = 0; index < entries.length; index++) {
    sum += entries[index].score;
  }
  return sum;
}

function streakBonus(streak) {
  const bonus = 1;
  if (streak >= 7) {
    // [BadCode][DCL-01] const 로 선언한 bonus 에 값을 다시 대입
    bonus = 2;
  }
  return bonus;
}

function feedPages(total) {
  var perPage = 15;
  // [BadCode][TYP-09] 숫자 값을 함수처럼 호출
  var pages = Math.ceil(total / perPage());
  return pages;
}

function trimFeed(entries, limit) {
  var holder = { items: entries.slice(0, limit) };
  var ids = holder.items.map(entry => entry.id);
  // [BadCode][API-17] 변수는 delete 로 삭제할 수 없음
  delete holder;
  return ids;
}

function appendEntries(feed, extra) {
  let merged = [];
  for (const entry of feed) {
    merged.push(entry);
  }
  // [BadCode][API-19] concat 결과를 사용하지 않음 (원본 배열은 바뀌지 않음)
  merged.concat(extra);
  return merged;
}

function latestIds(entries) {
  const ids = [];
  // [BadCode][COL-15] length 이하(<=)로 비교한 뒤 배열을 읽음
  for (var i = 0; i <= entries.length; i++) {
    ids.push(entries[i].id);
  }
  return ids;
}

function memberIds(entries) {
  const ids = [];
  // [BadCode][CTL-13] for 종료 조건에 != 사용
  for (let i = 0; i != entries.length; i++) {
    ids.push(entries[i].memberId);
  }
  return ids;
}

function markActive(entry) {
  // [BadCode][OOP-28] 문자열은 prototype 으로 지정할 수 없음
  Object.setPrototypeOf(entry, 'activity');
  return entry;
}

function rankEntries(entries) {
  return entries.slice().sort((a, b) => a.score - b.score || a.id - b.id);
}

// [BadCode][OOP-14] 내장 함수 escape 를 같은 이름의 함수로 덮어씀
function escape(value) {
  return String(value).replace(/[<>]/g, '');
}

function feedLabel(entry) {
  return escape(entry.label);
}

module.exports = {
  ActivityEntry, LikeActivity, recordActivity, parseScore, totalScore, sumScores, streakBonus, feedPages, trimFeed,
  appendEntries, latestIds, memberIds, markActive, rankEntries, feedLabel
};
