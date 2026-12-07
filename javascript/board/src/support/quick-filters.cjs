// 목록 화면용 간단한 필터/변환 (구형 스크립트 호환 모듈)

function activeMembers(members) {
  // [GoodCode][STY-19] 표준 화살표 함수 사용
  return members.filter((member) => member.status === 'ACTIVE');
}

function titlesOf(posts) {
  // [GoodCode][STY-19] 표준 화살표 함수 사용
  return posts.map((post) => post.title.trim());
}

function withTax(prices) {
  // [GoodCode][STY-19] 표준 화살표 함수 사용
  return prices.map((price) => price * 1.1);
}

module.exports = { activeMembers, titlesOf, withTax };
