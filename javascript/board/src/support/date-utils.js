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
  // [BadCode][CTL-14] 종료 조건(i < count)과 반대 방향(i--)으로 증감
  for (let i = count - 1; i < count; i--) {
    if (i < 0) {
      break;
    }
    days.push(formatDate(now - i * DAY_MS));
  }
  return days;
}

module.exports = { DAY_MS, formatDate, isExpired, lastNDays };
