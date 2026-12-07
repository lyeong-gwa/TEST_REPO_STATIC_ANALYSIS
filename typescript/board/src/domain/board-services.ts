// 게시판 서비스 인터페이스 (TypeScript 타입 선언)
export interface PostItem {
  id: number;
}

export interface CommentItem {
  id: number;
}

export interface PostService {
  listPosts(): PostItem[];
  // [GoodCode][OOP-32] 매개변수 목록이 달라 선택될 수 있는 오버로드로 수정
  listPosts(limit: number): number[];
}

export interface CommentService {
  listComments(): CommentItem[];
  // [GoodCode][OOP-32] 매개변수 목록이 달라 선택될 수 있는 오버로드로 수정
  listComments(limit: number): string[];
}

export interface TagService {
  collect<T>(): Array<T>;
  // [BadCode][OOP-32] 타입 매개변수 차이만 있어 도달할 수 없는 오버로드
  collect(): Array<any>;
}

export function countPosts(service: PostService): number {
  return service.listPosts().length;
}

export function countComments(service: CommentService): number {
  return service.listComments().length;
}

export function countTags(service: TagService): number {
  return service.collect().length;
}
