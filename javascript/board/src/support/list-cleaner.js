// 목록에서 조건에 맞는 항목을 제자리에서 제거하는 도우미 모음

function purgeClosedPosts(posts) {
  for (let i = 0; i < posts.length; i++) {
    if (posts[i].closed) {
      // [GoodCode][COL-18] 삭제 후 인덱스를 되돌려 다음 요소도 검사
      posts.splice(i, 1);
      i--;
    }
  }
  return posts;
}

function dropReadNotifications(notifications) {
  for (let idx = 0; idx < notifications.length; idx++) {
    if (notifications[idx].read) {
      // [GoodCode][COL-18] 읽은 알림을 지운 뒤 인덱스를 되돌림
      notifications.splice(idx, 1);
      idx--;
    }
  }
  return notifications;
}

function removeBlankTags(tags) {
  for (let n = 0; n < tags.length; n++) {
    if (tags[n].trim() === '') {
      // [GoodCode][COL-18] 빈 태그를 지운 뒤 같은 위치를 다시 검사
      tags.splice(n, 1);
      n--;
    }
  }
  return tags;
}

module.exports = { purgeClosedPosts, dropReadNotifications, removeBlankTags };
