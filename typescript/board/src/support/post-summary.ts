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
  // [GoodCode][DCL-08] 변수명이 겹치지 않도록 변경
  var { name, label: fileLabel } = file;
  return `${name} ${fileLabel}`;
}
