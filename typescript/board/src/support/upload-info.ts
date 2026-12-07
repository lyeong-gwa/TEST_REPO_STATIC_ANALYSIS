// 첨부 업로드 규칙과 크기 표시
export const UPLOAD_RULES = {
  // [BadCode][COL-17] maxFiles 속성이 뒤에서 같은 값으로 다시 정의됨
  maxFiles: 5,
  maxBytes: 5242880,
  maxFiles: 5,
};

export function formatSize(bytes: number): string {
  // [BadCode][DCL-03][BLK-11] 같은 이름의 함수 unitOf 가 두 번 선언됨
  function unitOf(value: number): string {
    return value >= 1024 ? 'KB' : 'B';
  }
  function unitOf(value: number): string {
    return value >= 1048576 ? 'MB' : value >= 1024 ? 'KB' : 'B';
  }
  return `${bytes} ${unitOf(bytes)}`;
}

export function allowedNames(names: string[], extra: string[]): string[] {
  // [BadCode][API-19] concat 결과를 사용하지 않음 (원본 배열은 바뀌지 않음)
  names.concat(extra);
  return names;
}
