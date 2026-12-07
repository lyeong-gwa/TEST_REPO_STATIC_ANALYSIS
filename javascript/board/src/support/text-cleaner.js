// 게시글 본문 정제: 태그 제거, 앞뒤 공백 제거, 태그 입력 분리.
function stripTags(content) {
  // [GoodCode][REG-11] 정규식 리터럴 사용
  return content.replace(/<[^>]*>/g, '');
}

function trimEdges(content) {
  // [GoodCode][REG-11] 정규식 리터럴 사용
  return content.replace(/^\s+|\s+$/g, '');
}

function splitTags(input) {
  // [GoodCode][REG-11] 정규식 리터럴 사용
  return input.split(/\s*,\s*/);
}

module.exports = { stripTags, trimEdges, splitTags };
