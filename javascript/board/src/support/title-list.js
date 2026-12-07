// 게시글 제목 목록 (최근 글, 요약 표시, 정렬, 작성자별 집계)

const SORT_LABELS = {
  // [BadCode][COL-17] latest 속성이 뒤에서 다시 정의됨
  latest: '최신순',
  views: '조회순',
  latest: '최신순'
};

function allTitles(posts) {
  const titles = [];
  // [BadCode][COL-15] length 이하(<=)로 비교한 뒤 배열을 읽음
  for (var i = 0; i <= posts.length; i++) {
    titles.push(posts[i].title);
  }
  return titles;
}

function takeTitles(posts, limit) {
  const titles = [];
  // [BadCode][CTL-12] 종료 조건 변수(titles)와 증감 변수(i)가 다름
  for (let i = 0; titles.length < limit; i++) {
    if (i >= posts.length) {
      break;
    }
    titles.push(posts[i].title);
  }
  return titles;
}

function lastTitles(posts, count) {
  const result = [];
  // [BadCode][CTL-14] 조건(i < posts.length)은 증가 방향인데 갱신은 감소(i--)
  for (let i = posts.length - 1; i < posts.length; i--) {
    if (i < posts.length - count || i < 0) {
      break;
    }
    result.push(posts[i].title);
  }
  return result;
}

function mergeTitles(first, second) {
  let merged = [];
  for (const title of first) {
    merged.push(title);
  }
  // [BadCode][API-19] concat 결과를 사용하지 않음 (원본 배열은 바뀌지 않음)
  merged.concat(second);
  return merged;
}

function shortTitle(title, wide) {
  const limit = 30;
  if (wide) {
    // [BadCode][DCL-01] const 로 선언한 limit 에 값을 다시 대입
    limit = 60;
  }
  return title.length > limit ? `${title.slice(0, limit)}...` : title;
}

function titlePages(count) {
  var perPage = 20;
  // [BadCode][TYP-09] 숫자 값을 함수처럼 호출
  var pages = Math.ceil(count / perPage());
  return pages;
}

function countByAuthor(posts, authorId) {
  // [BadCode][DCL-02] count 가 같은 var 문에서 두 번 선언됨
  var count, i = 0, count = 0;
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
    // [BadCode][DCL-03] 같은 이름의 함수 compare 가 두 번 선언됨
    function compare(a, b) {
      return b.localeCompare(a);
    }
    function compare(a, b) {
      return a.localeCompare(b);
    }
    sorted.sort(compare);
  }
  return sorted;
}

function prefixedTitle(post) {
  var board = null;
  // [BadCode][TYP-11] null 값이 문자열 "null" 로 변환되어 붙음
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
  // [BadCode][STY-17] 문장 끝 세미콜론 없이 자동 세미콜론 삽입에 의존
  summary.tagCount = post.tags.length
  return summary;
}

module.exports = {
  SORT_LABELS, allTitles, takeTitles, lastTitles, mergeTitles, shortTitle, titlePages, countByAuthor, sortTitles,
  prefixedTitle, toSummary
};
