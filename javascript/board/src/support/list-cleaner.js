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