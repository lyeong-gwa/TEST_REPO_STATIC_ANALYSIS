// 인기글, 활동 회원 순위 계산
function limitFor(size) {
  if (size > 10) {
    // [GoodCode][CTL-05] 바깥 조건과 모순되지 않는 비교로 수정
    if (size > 50) {
      return 50;
    }
    return 10;
  }
  return size;
}

function windowFor(page) {
  if (page >= 1) {
    // [GoodCode][CTL-05] 바깥 조건과 모순되지 않는 비교로 수정
    if (page > 1000) {
      return 1000;
    }
    return page;
  }
  return 1;
}

function topPosts(posts, legacy) {
  // [GoodCode][DCL-06] 사용하기 전에 선언
  let limit = Math.min(posts.length, 10);
  if (legacy) {
    return posts.slice(limit);
  }
  return posts.slice(0, limit);
}

function recentComments(comments, legacy) {
  // [GoodCode][DCL-06] 사용하기 전에 선언
  let size = Math.min(comments.length, 20);
  if (legacy) {
    return comments.slice(size);
  }
  return comments.slice(-size);
}

function hotTags(tags, legacy) {
  // [GoodCode][DCL-06] 사용하기 전에 선언
  let count = Math.min(tags.length, 5);
  if (legacy) {
    return tags.slice(count);
  }
  return tags.slice(0, count);
}

module.exports = { limitFor, windowFor, topPosts, recentComments, hotTags };
