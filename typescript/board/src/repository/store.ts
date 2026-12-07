import type { Attachment, Comment, Member, Notification, Post } from '../domain/types';

// 메모리 저장소 (게시판 전체 데이터)
export class BoardStore {
  members: Member[] = [];
  posts: Post[] = [];
  comments: Comment[] = [];
  attachments: Attachment[] = [];
  notifications: Notification[] = [];

  findMember(id: number): Member | undefined {
    return this.members.find((m) => m.id === id);
  }

  findPost(id: number): Post | undefined {
    return this.posts.find((p) => p.id === id);
  }

  commentsOf(postId: number): Comment[] {
    return this.comments.filter((c) => c.postId === postId);
  }

  attachmentsOf(postId: number): Attachment[] {
    return this.attachments.filter((a) => a.postId === postId);
  }
}

export function createSeedStore(): BoardStore {
  const store = new BoardStore();
  store.members.push(
    { id: 1, name: '김관리', email: 'admin@example.com', grade: 'VIP', point: 3200, active: true, city: '서울', street: '세종대로 1' },
    { id: 2, name: '이회원', email: 'lee@example.com', grade: 'GOLD', point: 1500, active: true, city: '부산', street: '해운대로 22' },
    { id: 3, name: '박신규', email: 'park@example.com', grade: 'BASIC', point: 40, active: true, city: '대전', street: '둔산로 5' },
  );
  store.posts.push(
    { id: 1, authorId: 1, categoryId: 1, title: '공지사항 안내', body: '게시판 이용 규칙입니다.', hits: 120, likes: 8, status: 'OPEN', closed: false, tags: ['공지', '규칙'], createdAt: 1700000000000 },
    { id: 2, authorId: 2, categoryId: 2, title: '자유 글 하나', body: '안녕하세요.', hits: 45, likes: 3, status: 'OPEN', closed: false, tags: ['잡담'], createdAt: 1700100000000 },
    { id: 3, authorId: 3, categoryId: 2, title: '마감된 글', body: '이벤트가 끝났습니다.', hits: 10, likes: 0, status: 'CLOSED', closed: true, tags: [], createdAt: 1700200000000 },
    { id: 4, authorId: 2, categoryId: 3, title: '질문 있습니다', body: '업로드는 어떻게 하나요?', hits: 77, likes: 1, status: 'OPEN', closed: false, tags: ['질문', '첨부'], createdAt: 1700300000000 },
  );
  store.comments.push(
    { id: 1, postId: 1, authorId: 2, body: '확인했습니다.', locked: false },
    { id: 2, postId: 1, authorId: 3, body: '감사합니다.', locked: false },
    { id: 3, postId: 4, authorId: 1, body: '첨부 버튼을 누르세요.', locked: false },
  );
  store.attachments.push(
    { id: 1, postId: 4, name: 'guide.pdf', size: 20480 },
    { id: 2, postId: 4, name: 'screen.png', size: 512000 },
    { id: 3, postId: 1, name: 'rules.pdf', size: 10240 },
  );
  store.notifications.push(
    { id: 1, memberId: 2, kind: 'NOTICE', message: '새 공지가 등록되었습니다.', read: false },
    { id: 2, memberId: 2, kind: 'COMMENT', message: '댓글이 달렸습니다.', read: true },
    { id: 3, memberId: 3, kind: 'NOTICE', message: '새 공지가 등록되었습니다.', read: true },
  );
  return store;
}
