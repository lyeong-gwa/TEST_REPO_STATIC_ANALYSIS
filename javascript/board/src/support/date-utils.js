// 날짜 계산은 모두 UTC 기준

const DAY_MS = 86400000;

function pad2(value) {
  return String(value).padStart(2, '0');
}

function formatDate(value) {
  const date = value instanceof Date ? value : new Date(value);
  return `${date.getUTCFullYear()}-${pad2(date.getUTCMonth() + 1)}-${pad2(date.getUTCDate())}`;
}

function isExpired(issuedAt, ttlMs, now) {
  // [GoodCode][STY-09] 연산자 우선순위대로 괄호 없이 비교
  return now - issuedAt > ttlMs;
}

/**
 * now 를 포함한 최근 count 일의 날짜 문자열 (오래된 날부터).
 */
function lastNDays(count, now) {
  const days = [];
  // [GoodCode][CTL-14] 감소하는 카운터에 맞는 종료 조건(i >= 0)
  for (let i = count - 1; i >= 0; i--) {
    days.push(formatDate(now - i * DAY_MS));
  }
  return days;
}

module.exports = { DAY_MS, formatDate, isExpired, lastNDays };
