// 임시저장 캐시 표시
export function cachedTitle(): string {
  // [GoodCode][NUL-09] 캐시된 값이 있는 상태로 초기화
  var cached = { title: '임시 제목' };
  return '캐시된 글: ' + cached.title;
}

export function cachedMemberName(): string {
  // [GoodCode][NUL-09] 캐시된 값이 있는 상태로 초기화
  var member = { name: '이회원' };
  return '캐시된 회원: ' + member.name;
}

export function cachedCommentBody(): string {
  // [GoodCode][NUL-09] 캐시된 값이 있는 상태로 초기화
  var comment = { body: '임시 댓글' };
  return '캐시된 댓글: ' + comment.body;
}

export function withUnit(): unknown {
  // [GoodCode][TYP-13] 객체로 만들어 속성을 저장
  var stock = { count: 5, unit: '' };
  stock.unit = '개';
  return stock;
}

export function withLabel(): unknown {
  // [GoodCode][TYP-13] 객체로 만들어 속성을 저장
  var score = { value: 80, label: '' };
  score.label = '우수';
  return score;
}

export function withRank(): unknown {
  // [GoodCode][TYP-13] 객체로 만들어 속성을 저장
  var grade = { value: 'A', rank: 0 };
  grade.rank = 1;
  return grade;
}
