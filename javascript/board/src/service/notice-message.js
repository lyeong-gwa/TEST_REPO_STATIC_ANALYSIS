// 알림 문구 생성
function welcomeMessage(memberName, boardName) {
  const title = `[${boardName}] 게시판`;
  if (!memberName) {
    return title;
  }
  // [BadCode][STR-18] 일반 따옴표 문자열 안의 ${} 는 치환되지 않고 글자 그대로 출력됨
  const greeting = '안녕하세요 ${memberName}님';
  return `${title} ${greeting}`;
}

function commentNotice(authorName, postTitle) {
  const head = `[댓글] ${postTitle}`;
  if (!authorName) {
    return head;
  }
  // [BadCode][STR-18] 일반 따옴표 문자열 안의 ${} 는 치환되지 않고 글자 그대로 출력됨
  const body = "${authorName}님이 댓글을 남겼습니다";
  return `${head} - ${body}`;
}

function reportNotice(reason, count) {
  const head = `[신고 ${count}건]`;
  if (!reason) {
    return head;
  }
  // [BadCode][STR-18] 일반 따옴표 문자열 안의 ${} 는 치환되지 않고 글자 그대로 출력됨
  const body = '사유: ${reason}';
  return `${head} ${body}`;
}

module.exports = { welcomeMessage, commentNotice, reportNotice };
