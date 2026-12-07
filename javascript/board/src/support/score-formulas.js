// 게시글 인기 점수 계산식 (조회/추천/댓글 점수 목록을 입력으로 받는다)
function sumScores(scores) {
  let total = 0;
  for (const score of scores) {
    total += score;
  }
  return total;
}

function averageScore(scores) {
  if (scores.length === 0) {
    return 0;
  }
  // [GoodCode][MOD-02] 지역 함수로 선언한 뒤 호출
  return sumScores(scores) / scores.length;
}

function gradeOf(scores) {
  // [GoodCode][MOD-02] 지역 함수로 선언한 뒤 호출
  const average = averageScore(scores);
  if (average >= 8) {
    return 'HOT';
  }
  return average >= 4 ? 'WARM' : 'COLD';
}

function summaryOf(scores) {
  // [GoodCode][MOD-02] 지역 함수로 선언한 뒤 호출
  return `${gradeOf(scores)}/${scores.length}`;
}

exports.sumScores = sumScores;
exports.averageScore = averageScore;
exports.gradeOf = gradeOf;
exports.summaryOf = summaryOf;
