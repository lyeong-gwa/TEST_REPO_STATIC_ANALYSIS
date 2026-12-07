// 요청 파라미터 검증/변환
function isBlank(value) {
  // [BadCode][TYP-14] typeof 가 반환하지 않는 'str' 과 비교 (항상 false)
  if (typeof value === 'str') {
    return value.trim().length === 0;
  }
  return value === null || value === undefined;
}

function toPageNumber(value) {
  // [BadCode][TYP-14] typeof 가 반환하지 않는 'int' 와 비교 (항상 false)
  if (typeof value === 'int') {
    return value;
  }
  return Number.parseInt(value, 10);
}

function toFlag(value) {
  // [BadCode][TYP-14] typeof 가 반환하지 않는 'bool' 과 비교 (항상 false)
  if (typeof value === 'bool') {
    return value;
  }
  return value === 'true';
}

module.exports = { isBlank, toPageNumber, toFlag };
