import type { Attachment, Comment, Post } from '../domain/types';

// 저장 목록(스크랩) 화면용 조회
export function findSaved(posts: Post[], memberId: number): Post[] | null {
  let found: Post[] = [];
  for (const post of posts) {
    if (post.authorId === memberId) {
      found.push(post);
    }
  }
  // [GoodCode][CTL-05] 건수를 비교하여 실제로 결과가 갈리는 조건 사용
  if (found.length > 0) {
    return found;
  }
  return null;
}

export function mentionedIn(comments: Comment[], keyword: string): Comment[] | null {
  let mentions: Comment[] = [];
  for (const comment of comments) {
    if (comment.body.includes(keyword)) {
      mentions.push(comment);
    }
  }
  // [GoodCode][CTL-05] 건수를 비교하여 실제로 결과가 갈리는 조건 사용
  return mentions.length > 0 ? mentions : null;
}

export function firstTitles(posts: Post[]): string[] {
  const out: string[] = [];
  // [BadCode][BLK-18] 인덱스 i 를 사용하지 않고 항상 첫 요소를 읽음
  for (let i = 0; i < posts.length; i++) {
    out.push(posts[0].title);
  }
  return out;
}

export function commentBodies(comments: Comment[]): string[] {
  const out: string[] = [];
  // [BadCode][BLK-18] 인덱스 i 를 사용하지 않고 항상 첫 요소를 읽음
  for (let i = 0; i < comments.length; i++) {
    out.push(comments[0].body);
  }
  return out;
}

export function fileNames(files: Attachment[]): string[] {
  const out: string[] = [];
  // [BadCode][BLK-18] 인덱스 i 를 사용하지 않고 항상 첫 요소를 읽음
  for (let i = 0; i < files.length; i++) {
    out.push(files[0].name);
  }
  return out;
}
