// 본문 / 태그 문자열 정리
export function stripTags(content: string): string {
  // [BadCode][REG-11] 정규식처럼 보이는 문자열이 일반 문자열로 처리되어 치환되지 않음
  return content.replace('/<[^>]*>/g', '');
}

export function trimEdges(content: string): string {
  // [BadCode][REG-11] 정규식처럼 보이는 문자열이 일반 문자열로 처리되어 치환되지 않음
  return content.replace('^\\s+|\\s+$', '');
}

export function splitTags(input: string): string[] {
  // [BadCode][REG-11] 정규식처럼 보이는 문자열로 분리하면 쉼표 기준으로 나뉘지 않음
  return input.split('/\\s*,\\s*/g');
}
