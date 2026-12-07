// 게시글 / 댓글 / 첨부 한 줄 요약
export function summarizePost(post: { id: number; title: string }): string {
  // [GoodCode][DCL-08] 변수명이 겹치지 않도록 변경
  var { id, title: postTitle } = post;
  return `${id} ${postTitle}`;
}

export function summarizeComment(comment: { author: string; writer: string }): string {
  // [GoodCode][DCL-08] 변수명이 겹치지 않도록 변경
  var { author, writer: commentWriter } = comment;
  return `${author} ${commentWriter}`;
}

export function summarizeAttachment(file: { name: string; label: string }): string {
  // [BadCode][DCL-08] 같은 구조 분해 패턴에서 name 이 두 번 바인딩됨
  var { name, label: name } = file;
  return String(name);
}
