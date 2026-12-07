// 게시글 본문 정제: 태그 제거, 앞뒤 공백 제거, 태그 입력 분리.
function stripTags(content) {
  // [BadCode][REG-11] 정규식처럼 보이는 문자열이 일반 문자열로 처리되어 치환되지 않음
  return content.replace('/<[^>]*>/g', '');
}

function trimEdges(content) {
  // [BadCode][REG-11] 정규식처럼 보이는 문자열이 일반 문자열로 처리되어 치환되지 않음
  return content.replace('^\\s+|\\s+$', '');
}

function splitTags(input) {
  // [BadCode][REG-11] 정규식처럼 보이는 문자열로 분리하면 쉼표 기준으로 나뉘지 않음
  return input.split('/\\s*,\\s*/g');
}

module.exports = { stripTags, trimEdges, splitTags };
