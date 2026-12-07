// 알림 문구 조합
export function welcomeMessage(memberName: string, boardName: string): string {
  const title = `[${boardName}] 게시판`;
  // [BadCode][STR-18] 일반 따옴표 문자열 안의 ${} 는 치환되지 않고 문자 그대로 출력됨
  const greeting = '안녕하세요 ${memberName}님';
  return `${title} ${greeting}`;
}

export function commentMessage(boardName: string, authorName: string): string {
  const head = `[${boardName}] 새 댓글`;
  // [BadCode][STR-18] 일반 따옴표 문자열 안의 ${} 는 치환되지 않고 문자 그대로 출력됨
  const body = "${authorName}님의 댓글이 등록되었습니다";
  return `${head} - ${body}`;
}

export function reportMessage(boardName: string, reason: string): string {
  const head = `[${boardName}] 신고 접수`;
  // [BadCode][STR-18] 일반 따옴표 문자열 안의 ${} 는 치환되지 않고 문자 그대로 출력됨
  const body = '사유: ${reason}';
  return `${head} ${body}`;
}
