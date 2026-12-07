// 요청 파라미터 검증/변환
function isBlank(value) {
  // [GoodCode][TYP-14] typeof 가 반환하는 올바른 타입 문자열 사용
  if (typeof value === 'string') {
    return value.trim().length === 0;
  }
  return value === null || value === undefined;
}

function toPageNumber(value) {
  // [GoodCode][TYP-14] typeof 가 반환하는 올바른 타입 문자열 사용
  if (typeof value === 'number') {
    return value;
  }
  return Number.parseInt(value, 10);
}

function toFlag(value) {
  // [GoodCode][TYP-14] typeof 가 반환하는 올바른 타입 문자열 사용
  if (typeof value === 'boolean') {
    return value;
  }
  return value === 'true';
}

module.exports = { isBlank, toPageNumber, toFlag };
