// 회원, 게시글, 첨부파일 한 줄 요약
function cardLine(member) {
  // [GoodCode][STY-22] 객체 이름을 명시하여 접근
  return member.name + '(' + member.id + ')';
}

function postHeader(post) {
  // [GoodCode][STY-22] 객체 이름을 명시하여 접근
  return post.title + ' - ' + post.author;
}

function fileLine(file) {