// 게시판 도메인 타입 (회원, 게시글, 댓글, 첨부, 알림)
export type Grade = 'BASIC' | 'SILVER' | 'GOLD' | 'VIP';
export type PostStatus = 'DRAFT' | 'OPEN' | 'HIDDEN' | 'CLOSED' | 'DELETED';
export type NotificationKind = 'NOTICE' | 'DIGEST' | 'COMMENT' | 'REPORT';

export interface Member {
  id: number;
  name: string;
  email: string;
  grade: Grade;
  point: number;
  active: boolean;
  city: string;
  street: string;
}

export interface Post {
  id: number;
  authorId: number;
  categoryId: number;
  title: string;
  body: string;
  hits: number;
  likes: number;
  status: PostStatus;
  closed: boolean;
  tags: string[];
  createdAt: number;
}

export interface Comment {
  id: number;
  postId: number;
  authorId: number;
  body: string;
  locked: boolean;
}

export interface Attachment {
  id: number;
  postId: number;
  name: string;
  size: number;
}

export interface Notification {
  id: number;
  memberId: number;
  kind: NotificationKind;
  message: string;
  read: boolean;
}
