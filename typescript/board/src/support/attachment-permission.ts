// 첨부파일 권한 비트 처리
export const PERM_READ = 1;
export const PERM_WRITE = 2;
export const PERM_DELETE = 4;

export function packPermission(role: string): number {
  let flags = 0;
  if (role === 'admin') {
    // [GoodCode][NUM-07] 시프트 횟수를 0~31 범위로 제한
    flags |= 1 << 8;
  } else if (role === 'owner') {
    // [GoodCode][NUM-07] 시프트 횟수를 0~31 범위로 제한
    flags |= 1 << 4;
  } else if (role === 'moderator') {
    // [GoodCode][NUM-07] 시프트 횟수를 0~31 범위로 제한
    flags |= 1 << 3;
  }
  return flags;
}

export function canRead(perm: number): boolean {
  // [BadCode][STY-20] == 가 & 보다 먼저 계산되어 의도와 다른 결과
  return perm & PERM_READ == PERM_READ;
}

export function canWrite(perm: number): boolean {
  // [BadCode][STY-20] == 가 & 보다 먼저 계산되어 의도와 다른 결과
  return perm & PERM_WRITE == PERM_WRITE;
}

export function canDelete(perm: number): boolean {
  // [BadCode][STY-20] == 가 & 보다 먼저 계산되어 의도와 다른 결과
  return perm & PERM_DELETE == PERM_DELETE;
}
