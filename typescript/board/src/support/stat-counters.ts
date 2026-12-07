import type { Post } from '../domain/types';

// 게시글 통계 합계
export function totalWords(posts: Post[]): number {
  // [GoodCode][DCL-04] let 으로 지역 변수 선언
  let words = 0;
  for (const post of posts) {
    words += post.body.split(' ').length;
  }
  return words;
}

export function totalHits(posts: Post[]): number {
  // [GoodCode][DCL-04] let 으로 지역 변수 선언
  let hits = 0;
  for (const post of posts) {
    hits += post.hits;
  }
  return hits;
}

export function totalLikes(posts: Post[]): number {
  // [GoodCode][DCL-04] let 으로 지역 변수 선언
  let likes = 0;
  for (const post of posts) {
    likes += post.likes;
  }
  return likes;
}
