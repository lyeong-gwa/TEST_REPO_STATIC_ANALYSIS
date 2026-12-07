// 첨부파일, 댓글, 태그 목록을 하나씩 꺼내 쓰는 순회 함수 (다음 개발 단계에서 목록 화면에 연결 예정)
function fileNames(files) {
  for (const file of files) {
    // [BadCode][FUN-09] function* 이 아닌 일반 함수에서 yield 사용
    yield file.name;
  }
}

function commentTexts(comments) {
  for (const comment of comments) {
    // [BadCode][FUN-09] function* 이 아닌 일반 함수에서 yield 사용
    yield comment.text;
  }
}

function tagLabels(tags) {
  for (const tag of tags) {
    // [BadCode][FUN-09] function* 이 아닌 일반 함수에서 yield 사용
    yield tag.label;
  }
}

module.exports = { fileNames, commentTexts, tagLabels };
