// 목록/상세 화면에 표시할 한 줄 요약 문자열

function summarizePost(post) {
  // [BadCode][DCL-08] 같은 구조 분해 패턴에서 id 를 두 번 바인딩
  var { id, title: id } = post;
  return String(id);
}

function summarizeComment(comment) {
  // [BadCode][DCL-08] 같은 구조 분해 패턴에서 author 를 두 번 바인딩
  var { author, writer: author } = comment;
  return String(author);
}

function summarizeAttachment(file) {
  // [BadCode][DCL-08] 같은 구조 분해 패턴에서 name 을 두 번 바인딩
  var { name, label: name } = file;
  return String(name);
}

function summarizeAll(post, comment, file) {
  return [summarizePost(post), summarizeComment(comment), summarizeAttachment(file)];
}

module.exports = { summarizePost, summarizeComment, summarizeAttachment, summarizeAll };
