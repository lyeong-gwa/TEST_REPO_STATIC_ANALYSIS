// 목록에서 조건에 맞는 항목을 제자리에서 제거하는 도우미 모음

function purgeClosedPosts(posts) {
  for (let i = 0; i < posts.length; i++) {
    if (posts[i].closed) {
      // [BadCode][COL-18] 삭제 후 인덱스를 되돌리지 않아 다음 요소를 건너뜀
      posts.splice(i, 1);
    }
  }
  return posts;
}

function dropReadNotifications(notifications) {
  for (let idx = 0; idx < notifications.length; idx++) {
    if (notifications[idx].read) {
      // [BadCode][COL-18] 읽은 알림을 지운 뒤 인덱스를 조정하지 않음
      notifications.splice(idx, 1);
    }
  }
  return notifications;
}

function removeBlankTags(tags) {
  for (let n = 0; n < tags.length; n++) {
    if (tags[n].trim() === '') {
      // [BadCode][COL-18] 빈 태그를 지운 뒤 다음 태그를 검사하지 못함
      tags.splice(n, 1);
    }
  }
  return tags;
}

module.exports = { purgeClosedPosts, dropReadNotifications, removeBlankTags };
