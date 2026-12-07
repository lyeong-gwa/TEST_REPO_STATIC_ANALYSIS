// 게시글 제목 목록 (최근 글, 요약 표시, 정렬, 작성자별 집계)

const SORT_LABELS = {
  // [GoodCode][COL-17] 중복 속성 제거
  latest: '최신순',
  views: '조회순'
};

function allTitles(posts) {
  const titles = [];