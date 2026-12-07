// 본문 / 태그 문자열 정리
export function stripTags(content: string): string {
  // [GoodCode][REG-11] 정규식 리터럴 사용
  return content.replace(/<[^>]*>/g, '');
}

export function trimEdges(content: string): string {
  // [GoodCode][REG-11] 정규식 리터럴 사용
  return content.replace(/^\s+|\s+$/g, '');
}

export function splitTags(input: string): string[] {
  // [GoodCode][REG-11] 정규식 리터럴 사용
  return input.split(/\s*,\s*/);
}
