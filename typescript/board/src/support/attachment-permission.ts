// 첨부파일 권한 비트 처리
export const PERM_READ = 1;
export const PERM_WRITE = 2;
export const PERM_DELETE = 4;

export function packPermission(role: string): number {
  let flags = 0;
  if (role === 'admin') {
    // [BadCode][NUM-07] 시프트 횟수 40 이 31 을 초과 (실제로는 40 % 32 = 8 로 처리됨)
    flags |= 1 << 40;
  } else if (role === 'owner') {
    // [BadCode][NUM-07] 시프트 횟수 36 이 31 을 초과 (실제로는 36 % 32 = 4 로 처리됨)
    flags |= 1 << 36;
  } else if (role === 'moderator') {
    // [BadCode][NUM-07] 시프트 횟수 35 가 31 을 초과 (실제로는 35 % 32 = 3 으로 처리됨)
    flags |= 1 << 35;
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
