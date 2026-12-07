import type { Comment, Post } from '../domain/types';

// 목록 크기 / 페이지 번호 / 인기 항목 선택
export function pageSizeFor(size: number): number {
  if (size > 10) {
    // [GoodCode][CTL-05] 바깥 조건과 모순되지 않는 비교(size > 50)로 수정
    if (size > 50) {
      return 50;
    }
    return 10;
  }
  return size;
}

export function normalizePage(page: number): number {
  if (page >= 1) {
    // [GoodCode][CTL-05] 바깥 조건과 모순되지 않는 비교(page > 1000)로 수정
    if (page > 1000) {
      return 1000;
    }
    return page;
  }
  return 1;
}

export function topPosts(posts: Post[], legacy: boolean): Post[] {
  if (legacy) {
    // [BadCode][DCL-06] limit 가 선언되기 전에 접근 (TDZ)
    return posts.slice(limit);
  }
  let limit = Math.min(posts.length, 10);
  return posts.slice(0, limit);
}

export function recentComments(comments: Comment[], legacy: boolean): Comment[] {
  if (legacy) {
    // [BadCode][DCL-06] size 가 선언되기 전에 접근 (TDZ)
    return comments.slice(size);
  }
  let size = Math.min(comments.length, 20);
  return comments.slice(-size);
}

export function hotTags(tags: string[], legacy: boolean): string[] {
  if (legacy) {
    // [BadCode][DCL-06] count 가 선언되기 전에 접근 (TDZ)
    return tags.slice(count);
  }
  let count = Math.min(tags.length, 5);
  return tags.slice(0, count);
}
