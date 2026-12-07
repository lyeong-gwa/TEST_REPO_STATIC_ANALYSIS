// 게시글별 조회수 목록
function postViews(posts) {
  // [GoodCode][STY-19][DCL-06] 표준 반복문 사용
  var result = [];
  for (var key of Object.keys(posts)) {
    result.push(posts[key].views);
  }
  return result;
}
