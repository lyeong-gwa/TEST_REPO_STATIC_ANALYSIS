// 게시글 인기 점수 계산식 (조회/추천/댓글 점수 목록을 입력으로 받는다)
exports.sumScores = function (scores) {
  let total = 0;
  for (const score of scores) {
    total += score;
  }
  return total;
};

exports.averageScore = function (scores) {
  if (scores.length === 0) {
    return 0;
  }
  // [BadCode][MOD-02] exports 한정자 없이 exports 속성 함수를 호출
  return sumScores(scores) / scores.length;
};

exports.gradeOf = function (scores) {
  // [BadCode][MOD-02] exports 한정자 없이 exports 속성 함수를 호출
  const average = averageScore(scores);
  if (average >= 8) {
    return 'HOT';
  }
  return average >= 4 ? 'WARM' : 'COLD';
};

exports.summaryOf = function (scores) {
  // [BadCode][MOD-02] exports 한정자 없이 exports 속성 함수를 호출
  return `${gradeOf(scores)}/${scores.length}`;
};
