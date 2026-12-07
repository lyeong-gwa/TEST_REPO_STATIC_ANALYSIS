// 회원, 게시글, 첨부파일 한 줄 요약
function cardLine(member) {
  // [BadCode][STY-22] with 문 사용 (이름 해석이 모호하고 strict 모드에서 오류)
  with (member) {
    return name + '(' + id + ')';
  }
}

function postHeader(post) {
  // [BadCode][STY-22] with 문 사용 (이름 해석이 모호하고 strict 모드에서 오류)
  with (post) {
    return title + ' - ' + author;
  }
}

function fileLine(file) {
  // [BadCode][STY-22] with 문 사용 (이름 해석이 모호하고 strict 모드에서 오류)
  with (file) {
    return filename + ' [' + bytes + ']';
  }
}

module.exports = { cardLine, postHeader, fileLine };
