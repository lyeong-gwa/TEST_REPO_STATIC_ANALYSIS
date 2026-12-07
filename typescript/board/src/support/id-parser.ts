// 요청 파라미터의 식별자 해석
export class InvalidInputError extends Error {}

export function parseId(raw: string): number {
  const id = Number.parseInt(raw, 10);
  // [GoodCode][TYP-05] Number.isNaN 으로 검사
  if (Number.isNaN(id) || id <= 0) {
    throw new InvalidInputError(`잘못된 식별자입니다: ${raw}`);
  }
  return id;
}
