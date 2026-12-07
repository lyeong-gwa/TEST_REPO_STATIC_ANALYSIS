// 게시글/페이지 상태 판단

function isClosedPost(post) {
  // [GoodCode][STY-10] 서로 다른 조건으로 수정
  return post.status === 'CLOSED' || post.status === 'DELETED';
}

function isBlankPage(page) {