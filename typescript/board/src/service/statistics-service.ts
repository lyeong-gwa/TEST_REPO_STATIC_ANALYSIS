import type { Post } from '../domain/types';

export interface StatusCounts {
  open: number;
  deleted: number;
  hidden: number;
  other: number;
}

// 게시글 상태별 통계
export function countByStatus(posts: Post[]): StatusCounts {
  const counts: StatusCounts = { open: 0, deleted: 0, hidden: 0, other: 0 };
  for (const post of posts) {
    switch (post.status) {
      case 'OPEN':
        counts.open += 1;
        break;
      case 'DELETED':
        counts.deleted += 1;
      // [BadCode][CTL-11] case 키워드가 빠진 HIDDEN 은 일반 레이블 (DELETED 에서 흘러내림)
      HIDDEN:
        counts.hidden += 1;
        break;
      default:
        counts.other += 1;
    }
  }
  return counts;
}
