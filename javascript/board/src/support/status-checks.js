// 게시글/페이지 상태 판단

function isClosedPost(post) {
  // [BadCode][STY-10] || 양쪽 피연산자가 동일함
  return post.status === 'CLOSED' || post.status === 'CLOSED';
}

function isBlankPage(page) {
  // [BadCode][STY-10] && 양쪽 피연산자가 동일함
  return page.items.length === 0 && page.items.length === 0;
}

function isSameReader(first, second) {
  // [BadCode][STY-10] && 양쪽 피연산자가 동일함
  return first.memberId === second.memberId && first.memberId === second.memberId;
}

module.exports = { isClosedPost, isBlankPage, isSameReader };
