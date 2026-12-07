import type { PostStatus } from './types';

// 게시글 상태별 표시 정보
export function statusLabel(status: PostStatus): string {
  const labels: string[] = [];
  switch (status) {
    case 'OPEN':
      labels.push('공개');
      break;
    case 'DRAFT':
      labels.push('임시저장');
    // [BadCode][CTL-11] case 키워드가 빠진 HIDDEN 은 일반 레이블 (DRAFT 에서 흘러내림)
    HIDDEN:
      labels.push('숨김');
      break;
    default:
      labels.push('기타');
  }
  return labels.join('/');
}
