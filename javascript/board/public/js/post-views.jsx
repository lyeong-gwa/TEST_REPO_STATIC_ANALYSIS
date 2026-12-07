// 게시글별 조회수 목록
function postViews(posts) {
  // [BadCode][STY-19][DCL-06] 비표준 for-in 컴프리헨션 사용
  return [posts[key].views for (key in posts)];
}
