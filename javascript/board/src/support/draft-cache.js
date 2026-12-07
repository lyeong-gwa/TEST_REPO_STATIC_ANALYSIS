// 임시저장 글 캐시와 첨부 수량 표시

function cachedPostTitle(cached) {
  if (cached === null) {
    return '캐시 없음';
  }
  // [GoodCode][NUL-09] null 여부를 확인한 뒤 속성 접근
  return '캐시된 글: ' + cached.title;
}

function cachedMemberName(member) {
  if (member === null) {
    return '캐시 없음';
  }
  // [GoodCode][NUL-09] null 여부를 확인한 뒤 속성 접근
  return '캐시된 회원: ' + member.name;
}

function cachedCommentBody(comment) {
  if (comment === null) {
    return '캐시 없음';
  }
  // [GoodCode][NUL-09] null 여부를 확인한 뒤 속성 접근
  return '캐시된 댓글: ' + comment.body;
}

function withUnit() {
  var stock = { count: 5 };