// 임시저장 글 캐시와 첨부 수량 표시

function cachedPostTitle() {
  var cached = null;
  // [BadCode][NUL-09] 항상 null 인 값의 속성에 접근
  return '캐시된 글: ' + cached.title;
}

function cachedMemberName() {
  var member = null;
  // [BadCode][NUL-09] 항상 null 인 값의 속성에 접근
  return '캐시된 회원: ' + member.name;
}

function cachedCommentBody() {
  var comment = null;
  // [BadCode][NUL-09] 항상 null 인 값의 속성에 접근
  return '캐시된 댓글: ' + comment.body;
}

function withUnit() {
  var stock = 5;
  // [BadCode][TYP-13] 숫자 원시 값에 속성 대입
  stock.unit = '개';
  return stock;
}

function withLabel() {
  var score = 80;
  // [BadCode][TYP-13] 숫자 원시 값에 속성 대입
  score.label = '우수';
  return score;
}

function withRank() {
  var grade = 'A';
  // [BadCode][TYP-13] 문자열 원시 값에 속성 대입
  grade.rank = 1;
  return grade;
}

module.exports = { cachedPostTitle, cachedMemberName, cachedCommentBody, withUnit, withLabel, withRank };
