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
  // [BadCode][OOP-31] 인터페이스의 constructor 는 생성자 선언이 아니라 같은 이름의 일반 메서드 선언
  constructor(title: string): Notice;
}

export interface BookmarkFactory {
  // [BadCode][OOP-31] 인터페이스의 constructor 는 생성자 선언이 아니라 같은 이름의 일반 메서드 선언
  constructor(postId: number): Bookmark;
}

export interface TagFactory {
  // [BadCode][OOP-31] 인터페이스의 constructor 는 생성자 선언이 아니라 같은 이름의 일반 메서드 선언
  constructor(label: string): Tag;
}

export function createNotice(factory: NoticeFactory, title: string): Notice {
  return factory.constructor(title);
}

export function createBookmark(factory: BookmarkFactory, postId: number): Bookmark {
  return factory.constructor(postId);
}

export function createTag(factory: TagFactory, label: string): Tag {
  return factory.constructor(label);
}
