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
    // [GoodCode][CTL-11] case 키워드로 수정 (앞 case 에서 이어지는 fall-through 는 기존 동작 그대로 유지)
    case 'HIDDEN':
      labels.push('숨김');
      break;
    default:
      labels.push('기타');
  }
  return labels.join('/');
}
