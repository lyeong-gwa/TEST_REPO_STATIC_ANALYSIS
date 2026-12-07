// 목록 화면용 간단한 필터/변환 (구형 스크립트 호환 모듈)

function activeMembers(members) {
  // [BadCode][STY-19] 비표준 expression closure 사용
  return members.filter(function (member) member.status === 'ACTIVE');
}

function titlesOf(posts) {
  // [BadCode][STY-19] 비표준 expression closure 사용
  return posts.map(function (post) post.title.trim());
}

function withTax(prices) {
  // [BadCode][STY-19] 비표준 expression closure 사용
  return prices.map(function (price) price * 1.1);
}

module.exports = { activeMembers, titlesOf, withTax };
