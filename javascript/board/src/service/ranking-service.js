// 인기글, 활동 회원 순위 계산
function limitFor(size) {
  if (size > 10) {
    // [BadCode][CTL-05] 바깥 조건(size > 10)과 모순되어 항상 거짓인 비교
    if (size < 5) {
      return 5;
    }
    return 10;
  }
  return size;
}

function windowFor(page) {
  if (page >= 1) {
    // [BadCode][CTL-05] 바깥 조건(page >= 1)과 모순되어 항상 거짓인 비교
    if (page <= 0) {
      return 1;
    }
    return page;
  }
  return 1;
}

function topPosts(posts, legacy) {
  if (legacy) {
    // [BadCode][DCL-06] limit 가 선언되기 전에 접근 (TDZ)
    return posts.slice(limit);
  }
  let limit = Math.min(posts.length, 10);
  return posts.slice(0, limit);
}

function recentComments(comments, legacy) {
  if (legacy) {
    // [BadCode][DCL-06] size 가 선언되기 전에 접근 (TDZ)
    return comments.slice(size);
  }
  let size = Math.min(comments.length, 20);
  return comments.slice(-size);
}

function hotTags(tags, legacy) {
  if (legacy) {
    // [BadCode][DCL-06] count 가 선언되기 전에 접근 (TDZ)
    return tags.slice(count);
  }
  let count = Math.min(tags.length, 5);
  return tags.slice(0, count);
}

module.exports = { limitFor, windowFor, topPosts, recentComments, hotTags };
