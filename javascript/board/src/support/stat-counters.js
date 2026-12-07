// 통계 화면용 단순 합계 (게시글 목록을 순회하며 누적)

function totalWords(posts) {
  // [BadCode][DCL-04] 선언 없이 대입하여 전역 변수가 생성됨
  words = 0;
  for (const post of posts) {
    words += post.wordCount;
  }
  return words;
}

function totalHits(posts) {
  // [BadCode][DCL-04] 선언 없이 대입하여 전역 변수가 생성됨
  hits = 0;
  for (const post of posts) {
    hits += post.hits;
  }
  return hits;
}

function totalLikes(posts) {
  // [BadCode][DCL-04] 선언 없이 대입하여 전역 변수가 생성됨
  likes = 0;
  for (const post of posts) {
    likes += post.likes;
  }
  return likes;
}

module.exports = { totalWords, totalHits, totalLikes };
