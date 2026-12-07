// 게시판 도메인 객체 생성기 (TypeScript 타입 선언)
export interface Notice {
  title: string;
}

export interface Bookmark {
  postId: number;
}

export interface Tag {
  label: string;
}

export interface NoticeFactory {
  // [GoodCode][OOP-31] 생성자 시그니처는 new 로 선언
  new (title: string): Notice;
}

export interface BookmarkFactory {
  // [GoodCode][OOP-31] 생성자 시그니처는 new 로 선언
  new (postId: number): Bookmark;
}

export interface TagFactory {
  // [GoodCode][OOP-31] 생성자 시그니처는 new 로 선언
  new (label: string): Tag;
}

export function createNotice(factory: NoticeFactory, title: string): Notice {
  return new factory(title);
}

export function createBookmark(factory: BookmarkFactory, postId: number): Bookmark {
  return new factory(postId);
}

export function createTag(factory: TagFactory, label: string): Tag {
  return new factory(label);
}
