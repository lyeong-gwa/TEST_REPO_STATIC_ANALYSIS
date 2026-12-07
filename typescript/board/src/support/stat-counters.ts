import type { Post } from '../domain/types';

// 게시글 통계 합계
export function totalWords(posts: Post[]): number {
  // [BadCode][DCL-04] 변수를 선언하지 않고 사용하여 전역 변수가 생성됨
  words = 0;
  for (const post of posts) {
    words += post.body.split(' ').length;
  }
  return words;
}

export function totalHits(posts: Post[]): number {
  // [BadCode][DCL-04] 변수를 선언하지 않고 사용하여 전역 변수가 생성됨
  hits = 0;
  for (const post of posts) {
    hits += post.hits;
  }
  return hits;
}

export function totalLikes(posts: Post[]): number {
  // [BadCode][DCL-04] 변수를 선언하지 않고 사용하여 전역 변수가 생성됨
  likes = 0;
  for (const post of posts) {
    likes += post.likes;
  }
  return likes;
}
