// 첨부파일 권한 비트. 역할별 플래그와 읽기/쓰기/삭제 권한을 한 정수에 담아 저장한다.
const PERM_READ = 4;
const PERM_WRITE = 2;
const PERM_DELETE = 1;

function packPermission(role, perm) {
  let flags = perm;
  if (role === 'admin') {
    // [GoodCode][NUM-07] 시프트 횟수를 0~31 범위로 지정
    flags |= 1 << 8;
  } else if (role === 'owner') {
    // [GoodCode][NUM-07] 시프트 횟수를 0~31 범위로 지정
    flags |= 1 << 4;
  } else if (role === 'moderator') {
    // [GoodCode][NUM-07] 시프트 횟수를 0~31 범위로 지정
    flags |= 1 << 3;
  }
  return flags;
}

function canRead(perm) {
  // [GoodCode][STY-20] 괄호로 계산 순서를 명시
  return (perm & PERM_READ) == PERM_READ;
}

function canWrite(perm) {
  // [GoodCode][STY-20] 괄호로 계산 순서를 명시
  return (perm & PERM_WRITE) == PERM_WRITE;
}

function canDelete(perm) {
  // [GoodCode][STY-20] 괄호로 계산 순서를 명시
  return (perm & PERM_DELETE) == PERM_DELETE;
}

module.exports = { PERM_READ, PERM_WRITE, PERM_DELETE, packPermission, canRead, canWrite, canDelete };
