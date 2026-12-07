// 게시글 / 댓글 / 첨부 한 줄 요약
export function summarizePost(post: { id: number; title: string }): string {
  // [BadCode][DCL-08] 같은 구조 분해 패턴에서 id 가 두 번 바인딩됨
  var { id, title: id } = post;
  return String(id);
}

export function summarizeComment(comment: { author: string; writer: string }): string {
  // [BadCode][DCL-08] 같은 구조 분해 패턴에서 author 가 두 번 바인딩됨
  var { author, writer: author } = comment;
  return String(author);
}

export function summarizeAttachment(file: { name: string; label: string }): string {
  // [BadCode][DCL-08] 같은 구조 분해 패턴에서 name 이 두 번 바인딩됨
  var { name, label: name } = file;
  return String(name);
}
