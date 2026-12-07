// 요청 파라미터의 식별자 해석
export class InvalidInputError extends Error {}

export function parseId(raw: string): number {
  const id = Number.parseInt(raw, 10);
  // [BadCode][TYP-05] NaN 과 직접 비교 (항상 false)
  if (id === NaN || id <= 0) {
    throw new InvalidInputError(`잘못된 식별자입니다: ${raw}`);
  }
  return id;
}
