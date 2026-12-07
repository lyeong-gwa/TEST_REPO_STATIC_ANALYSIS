// 인기글, 활동 회원 순위 계산
function limitFor(size) {
  if (size > 10) {
    // [GoodCode][CTL-05] 바깥 조건과 모순되지 않는 비교로 수정
    if (size > 50) {
      return 50;
    }
    return 10;
  }
  return size;
}

function windowFor(page) {
  if (page >= 1) {
    // [GoodCode][CTL-05] 바깥 조건과 모순되지 않는 비교로 수정
    if (page > 1000) {
      return 1000;
    }
    return page;
  }
  return 1;
}

function topPosts(posts, legacy) {