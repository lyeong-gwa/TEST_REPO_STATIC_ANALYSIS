// 게시글/페이지 상태 판단

function isClosedPost(post) {
  // [GoodCode][STY-10] 서로 다른 조건으로 수정
  return post.status === 'CLOSED' || post.status === 'DELETED';
}

function isBlankPage(page) {
  // [GoodCode][STY-10] 서로 다른 조건으로 수정
  return page.items.length === 0 && page.total === 0;
}

function isSameReader(first, second) {
  // [GoodCode][STY-10] 서로 다른 조건으로 수정
  return first.memberId === second.memberId && first.postId === second.postId;
}

module.exports = { isClosedPost, isBlankPage, isSameReader };
