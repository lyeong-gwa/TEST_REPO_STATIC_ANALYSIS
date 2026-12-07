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
  // [GoodCode][API-20] new 로 호출
  return new ActivityEntry(id, memberId, score);
}

function parseScore(text) {
  const score = Number.parseInt(text, 10);
  // [GoodCode][TYP-05] NaN 여부는 Number.isNaN() 으로 판단
  if (Number.isNaN(score)) {
    return 0;
  }
  return score;
}

function totalScore(entries) {
  // [GoodCode][STY-11][VAR-05] 다른 변수명 사용
  var scores = entries.map(entry => entry.score);
  var total = 0;
  for (var i = 0; i < scores.length; i++) {
    total += scores[i];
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
  // [GoodCode][DCL-01] 값이 바뀌는 변수는 let 으로 선언
  let bonus = 1;
  if (streak >= 7) {
    bonus = 2;
  }
  return bonus;
}

function feedPages(total) {
  var perPage = 15;
  // [GoodCode][TYP-09] 숫자 값을 그대로 사용
  var pages = Math.ceil(total / perPage);
  return pages;
}

function trimFeed(entries, limit) {
  var holder = { items: entries.slice(0, limit) };
  var ids = holder.items.map(entry => entry.id);
  // [GoodCode][API-17] 객체의 속성만 delete 로 삭제
  delete holder.items;
  return ids;
}

function appendEntries(feed, extra) {
  let merged = [];
  for (const entry of feed) {
    merged.push(entry);
  }
  // [GoodCode][API-19] 결과를 변수에 저장
  merged = merged.concat(extra);
  return merged;
}

function latestIds(entries) {
  const ids = [];
  // [GoodCode][COL-15] length 미만(<)으로 비교
  for (var i = 0; i < entries.length; i++) {
    ids.push(entries[i].id);
  }
  return ids;
}

function memberIds(entries) {
  const ids = [];
  // [GoodCode][CTL-13] 종료 조건에 < 사용
  for (let i = 0; i < entries.length; i++) {
    ids.push(entries[i].memberId);
  }
  return ids;
}

function markActive(entry) {
  // [GoodCode][OOP-28] 객체를 prototype 으로 지정
  Object.setPrototypeOf(entry, ActivityEntry.prototype);
  return entry;
}

function rankEntries(entries) {
  return entries.slice().sort((a, b) => a.score - b.score || a.id - b.id);
}

// [GoodCode][OOP-14] 내장 함수 이름과 겹치지 않는 함수명 사용
function escapeLabel(value) {
  return String(value).replace(/[<>]/g, '');
}

function feedLabel(entry) {
  return escapeLabel(entry.label);
}

module.exports = {
  ActivityEntry, LikeActivity, recordActivity, parseScore, totalScore, sumScores, streakBonus, feedPages, trimFeed,
  appendEntries, latestIds, memberIds, markActive, rankEntries, feedLabel
};
