// 입력값 검증 / 변환
export function isBlank(value: unknown): boolean {
  // [BadCode][TYP-14] typeof 가 반환하지 않는 'str' 과 비교 (항상 false)
  if (typeof value === 'str') {
    return value.trim().length === 0;
  }
  return value === null || value === undefined;
}

export function toPageNumber(value: unknown): number {
  // [BadCode][TYP-14] typeof 가 반환하지 않는 'int' 와 비교 (항상 false)
  if (typeof value === 'int') {
    return value;
  }
  return Number.parseInt(String(value), 10);
}

export function toFlag(value: unknown): boolean {
  // [BadCode][TYP-14] typeof 가 반환하지 않는 'bool' 과 비교 (항상 false)
  if (typeof value === 'bool') {
    return value;
  }
  return value === 'true';
}
