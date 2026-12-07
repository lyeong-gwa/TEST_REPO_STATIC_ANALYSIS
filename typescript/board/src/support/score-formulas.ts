// 게시글 인기 점수 계산식 (조회/추천/댓글 점수 목록을 입력으로 받는다)
// 레거시 CommonJS 형식 (ES 모듈 import/export 없이 require 로 불러온다)
// [GoodCode][MOD-02] 지역 함수로 선언한 뒤 exports 에 등록
function sumScores(scores: number[]): number {
  let total = 0;
  for (const score of scores) {
    total += score;
  }
  return total;
}

// [GoodCode][MOD-02] 지역 함수로 선언한 뒤 exports 에 등록
function averageScore(scores: number[]): number {
  if (scores.length === 0) {
    return 0;
  }
  return sumScores(scores) / scores.length;
}
