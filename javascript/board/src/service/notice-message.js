// 알림 문구 생성
function welcomeMessage(memberName, boardName) {
  const title = `[${boardName}] 게시판`;
  if (!memberName) {
    return title;
  }
  // [GoodCode][STR-18] 백틱(템플릿 리터럴) 사용
  const greeting = `안녕하세요 ${memberName}님`;
  return `${title} ${greeting}`;
}

function commentNotice(authorName, postTitle) {
  const head = `[댓글] ${postTitle}`;
  if (!authorName) {
    return head;
  }