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
  // [GoodCode][CTL-12] for...of 로 순회하고 개수 조건은 본문에서 검사
  for (const post of posts) {
    if (titles.length < limit) {
      titles.push(post.title);
    }
  }
  return titles;
}

function lastTitles(posts, count) {
  const result = [];
  // [GoodCode][CTL-14] 감소하는 카운터에 맞는 종료 조건(i >= 하한)
  for (let i = posts.length - 1; i >= Math.max(posts.length - count, 0); i--) {
    result.push(posts[i].title);
  }
  return result;
}

function mergeTitles(first, second) {
  let merged = [];
  for (const title of first) {
    merged.push(title);
  }
  // [GoodCode][API-19] 결과를 변수에 저장
  merged = merged.concat(second);
  return merged;
}

function shortTitle(title, wide) {
  // [GoodCode][DCL-01] 값이 바뀌는 변수는 let 으로 선언
  let limit = 30;
  if (wide) {
    limit = 60;
  }
  return title.length > limit ? `${title.slice(0, limit)}...` : title;
}

function titlePages(count) {
  var perPage = 20;
  // [GoodCode][TYP-09] 숫자 값을 그대로 사용
  var pages = Math.ceil(count / perPage);
  return pages;
}

function countByAuthor(posts, authorId) {
  // [GoodCode][DCL-02] 변수를 한 번만 선언
  var count = 0, i = 0;
  for (i = 0; i < posts.length; i++) {
    if (posts[i].authorId === authorId) {
      count += 1;
    }
  }
  return count;
}

function sortTitles(titles) {
  const sorted = titles.slice();
  if (sorted.length > 1) {
    // [GoodCode][DCL-03] 함수를 한 번만 선언
    function compare(a, b) {
      return a.localeCompare(b);
    }
    sorted.sort(compare);
  }
  return sorted;
}

function prefixedTitle(post) {
  var board = '';
  // [GoodCode][TYP-11] 빈 문자열로 초기화한 값을 연결
  return '[' + board + '] ' + post.title;
}

function toSummary(post) {
  const summary = {};
  summary.id = post.id;
  summary.title = shortTitle(post.title, false);
  summary.author = post.authorId;
  summary.views = post.viewCount;
  summary.likes = post.likeCount;
  summary.status = post.status;
  summary.notice = post.notice;
  summary.created = post.createdAt;
  summary.sortLabel = SORT_LABELS.latest;
  // [GoodCode][STY-17] 모든 문장 끝에 세미콜론 명시
  summary.tagCount = post.tags.length;
  return summary;
}

module.exports = {
  SORT_LABELS, allTitles, takeTitles, lastTitles, mergeTitles, shortTitle, titlePages, countByAuthor, sortTitles,
  prefixedTitle, toSummary
};
