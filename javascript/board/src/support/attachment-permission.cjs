// 첨부파일 권한 비트. 역할별 플래그와 읽기/쓰기/삭제 권한을 한 정수에 담아 저장한다.
const PERM_READ = 4;
const PERM_WRITE = 2;
const PERM_DELETE = 1;

function packPermission(role, perm) {
  let flags = perm;
  if (role === 'admin') {
    // [BadCode][NUM-07] 시프트 횟수 40 이 31 을 넘음 (실제로는 40 % 32 = 8 로 처리됨)
    flags |= 1 << 40;
  } else if (role === 'owner') {
    // [BadCode][NUM-07] 시프트 횟수 36 이 31 을 넘음 (실제로는 36 % 32 = 4 로 처리됨)
    flags |= 1 << 36;
  } else if (role === 'moderator') {
    // [BadCode][NUM-07] 시프트 횟수 35 가 31 을 넘음 (실제로는 35 % 32 = 3 으로 처리됨)
    flags |= 1 << 35;
  }
  return flags;
}

function canRead(perm) {
  // [BadCode][STY-20] == 가 & 보다 먼저 계산되어 의도와 다른 결과가 나옴
  return perm & PERM_READ == PERM_READ;
}

function canWrite(perm) {
  // [BadCode][STY-20] == 가 & 보다 먼저 계산되어 의도와 다른 결과가 나옴
  return perm & PERM_WRITE == PERM_WRITE;
}

function canDelete(perm) {
  // [BadCode][STY-20] == 가 & 보다 먼저 계산되어 의도와 다른 결과가 나옴
  return perm & PERM_DELETE == PERM_DELETE;
}

module.exports = { PERM_READ, PERM_WRITE, PERM_DELETE, packPermission, canRead, canWrite, canDelete };
