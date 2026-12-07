// 게시판 서비스 인터페이스 (TypeScript 타입 선언)
export interface PostItem {
  id: number;
}

export interface CommentItem {
  id: number;
}

export interface PostService {
  // [GoodCode][OOP-32] 반환 타입을 유니온으로 합쳐 하나의 시그니처로 선언
  listPosts(): PostItem[] | number[];
}

export interface CommentService {
  // [GoodCode][OOP-32] 반환 타입을 유니온으로 합쳐 하나의 시그니처로 선언
  listComments(): CommentItem[] | string[];
}

export interface TagService {
  collect(): Array<any>;
  // [GoodCode][OOP-32] 일반 시그니처를 뒤로 두어 두 시그니처 모두 선택될 수 있게 순서 조정
  collect<T>(): Array<T>;
}
