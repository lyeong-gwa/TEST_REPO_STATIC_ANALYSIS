import type { Post } from '../domain/types';

// 게시글 / 페이지 상태 검사
export interface PageInfo {
  items: string[];
  total: number;
}

export function isClosedPost(post: Post): boolean {
  // [BadCode][STY-10] 논리합 양쪽 피연산자가 동일함
  return post.status === 'CLOSED' || post.status === 'CLOSED';
}

export function isBlankPage(page: PageInfo): boolean {
  // [BadCode][STY-10] 논리곱 양쪽 피연산자가 동일함
  return page.items.length === 0 && page.items.length === 0;
}
