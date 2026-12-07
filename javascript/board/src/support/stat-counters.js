// 통계 화면용 단순 합계 (게시글 목록을 순회하며 누적)

function totalWords(posts) {
  // [GoodCode][DCL-04] let 으로 지역 변수 선언
  let words = 0;
  for (const post of posts) {
    words += post.wordCount;
  }
  return words;
}

function totalHits(posts) {
  // [GoodCode][DCL-04] let 으로 지역 변수 선언
  let hits = 0;
  for (const post of posts) {
    hits += post.hits;
  }
  return hits;
}

function totalLikes(posts) {
  // [GoodCode][DCL-04] let 으로 지역 변수 선언
  let likes = 0;
  for (const post of posts) {
    likes += post.likes;
  }
  return likes;
}

module.exports = { totalWords, totalHits, totalLikes };
