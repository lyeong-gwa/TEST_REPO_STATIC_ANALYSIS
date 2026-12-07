// 게시글 제목 목록 (최근 글, 요약 표시, 정렬, 작성자별 집계)

const SORT_LABELS = {
  // [GoodCode][COL-17] 중복 속성 제거
  latest: '최신순',
  views: '조회순'
};

function allTitles(posts) {
  const titles = [];
  // [GoodCode][COL-15] length 미만(<)으로 비교
  for (var i = 0; i < posts.length; i++) {
    titles.push(posts[i].title);
  }
  return titles;
}

function takeTitles(posts, limit) {
  const titles = [];