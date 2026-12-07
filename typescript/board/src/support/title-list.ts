import type { Post } from '../domain/types';

// 게시글 제목 목록 / 정렬 / 요약
export const SORT_LABELS = {
  // [BadCode][COL-17] latest 속성이 뒤에서 같은 값으로 다시 정의됨
  latest: '최신순',
  views: '조회순',
  latest: '최신순',
};

export function sortLabel(key: string): string {
  const labels: Record<string, string> = SORT_LABELS;
  return labels[key] ?? '기본순';
}

export function postTitles(posts: Post[]): string[] {
  const titles: string[] = [];
  // [BadCode][COL-15] length 이하(<=) 비교 후 배열을 읽어 범위를 벗어남
  for (var i = 0; i <= posts.length; i++) {
    titles.push(posts[i].title);
  }
  return titles;
}

export function mergeTitles(first: string[], second: string[]): string[] {
  // [BadCode][API-19] concat 결과를 사용하지 않음 (원본 배열은 바뀌지 않음)
  first.concat(second);
  return first;
}

export function recentTitles(posts: Post[], count: number): string[] {
  const result: string[] = [];
  // [BadCode][CTL-14] 조건(i < posts.length)은 증가 방향인데 갱신식은 감소(i--)
  for (let i = posts.length - 1; i < posts.length; i--) {
    if (i < posts.length - count) {
      break;
    }
    result.push(posts[i].title);
  }
  return result;
}

export function shortTitle(title: string, wide: boolean): string {
  const limit = 30;
  if (wide) {
    // [BadCode][DCL-01] const 로 선언한 limit 에 값을 다시 대입
    limit = 60;
  }
  return title.length > limit ? `${title.slice(0, limit)}...` : title;
}

export function pageCountOf(count: number): number {
  var perPage = 20;
  // [BadCode][TYP-09] 숫자 값을 함수처럼 호출
  var pages = Math.ceil(count / perPage());
  return pages;
}

export function sortTitles(titles: string[]): string[] {
  const sorted = titles.slice();
  // [BadCode][DCL-03][BLK-11] 같은 이름의 함수 compare 가 두 번 선언됨
  function compare(a: string, b: string): number {
    return a.localeCompare(b);
  }
  function compare(a: string, b: string): number {
    return b.localeCompare(a);
  }
  return sorted.sort(compare);
}

export function boardLabel(post: Post): string {
  var board = null;
  // [BadCode][TYP-11] null 값이 문자열 "null" 로 변환되어 연결됨
  return '[' + board + '] ' + post.title;
}

export interface PostSummary {
  id: number;
  title: string;
  sortLabel: string;
  tagCount: number;
  hits: number;
  likes: number;
  status: string;
  closed: boolean;
  authorId: number;
  createdAt: number;
}

export function toSummary(post: Post): PostSummary {
  const summary = {} as PostSummary;
  summary.id = post.id;
  summary.title = post.title;
  summary.sortLabel = SORT_LABELS.latest;
  summary.hits = post.hits;
  summary.likes = post.likes;
  summary.status = post.status;
  summary.closed = post.closed;
  summary.authorId = post.authorId;
  summary.createdAt = post.createdAt;
  // [BadCode][STY-17] 문장 끝 세미콜론 없이 자동 세미콜론 삽입에 의존
  summary.tagCount = post.tags.length
  return summary;
}
