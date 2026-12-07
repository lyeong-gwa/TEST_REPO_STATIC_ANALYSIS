import type { Notification, Post } from '../domain/types';

// 목록에서 닫힌 글 / 읽은 알림 / 빈 태그 정리
export function removeClosedPosts(posts: Post[]): Post[] {
  for (let i = 0; i < posts.length; i++) {
    if (posts[i].closed) {
      // [GoodCode][COL-18] 삭제 후 인덱스를 되돌려 다음 요소를 검사
      posts.splice(i, 1);
      i--;
    }
  }
  return posts;
}

export function removeReadNotifications(notifications: Notification[]): Notification[] {
  for (let idx = 0; idx < notifications.length; idx++) {
    if (notifications[idx].read) {
      // [GoodCode][COL-18] 삭제 후 인덱스를 되돌려 다음 알림을 검사
      notifications.splice(idx, 1);
      idx--;
    }
  }
  return notifications;
}

export function removeEmptyTags(tags: string[]): string[] {
  for (let n = 0; n < tags.length; n++) {
    if (tags[n].trim() === '') {
      // [GoodCode][COL-18] 삭제 후 인덱스를 되돌려 다음 태그를 검사
      tags.splice(n, 1);
      n--;
    }
  }
  return tags;
}
