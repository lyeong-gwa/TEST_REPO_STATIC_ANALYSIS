// 목록/상세 화면에 표시할 한 줄 요약 문자열

function summarizePost(post) {
  // [GoodCode][DCL-08] 변수명이 겹치지 않도록 분리
  var { id, title: heading } = post;
  return `${id}: ${heading}`;
}

function summarizeComment(comment) {
  // [GoodCode][DCL-08] 변수명이 겹치지 않도록 분리
  var { author, writer: replier } = comment;
  return `${author} -> ${replier}`;
}

function summarizeAttachment(file) {
  // [GoodCode][DCL-08] 변수명이 겹치지 않도록 분리
  var { name, label: caption } = file;
  return `${name} (${caption})`;
}

function summarizeAll(post, comment, file) {
  return [summarizePost(post), summarizeComment(comment), summarizeAttachment(file)];
}

module.exports = { summarizePost, summarizeComment, summarizeAttachment, summarizeAll };
