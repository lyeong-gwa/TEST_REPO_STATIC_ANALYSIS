import type { Member, Post } from '../domain/types';
import type { BoardStore } from '../repository/store';
import { AuditService } from './audit-service';
import { ForbiddenError, NotFoundError } from './errors';

// 게시글 조회 / 작성 / 삭제
export class PostService {
  constructor(
    private readonly store: BoardStore,
    private readonly audit: AuditService,
  ) {}

  get(id: number): Post {
    const post = this.store.findPost(id);
    if (!post) {
      throw new NotFoundError('게시글');
    }
    return post;
  }

  create(member: Member, title: string, body: string, categoryId: number): Post {
    const post: Post = {
      id: this.store.posts.length + 1,
      authorId: member.id,
      categoryId,
      title,
      body,
      hits: 0,
      likes: 0,
      status: 'OPEN',
      closed: false,
      tags: [],
      createdAt: Date.now(),
    };
    this.store.posts.push(post);
    return post;
  }

  canEdit(post: Post, member: Member): boolean {
    // [GoodCode][STY-10] 서로 다른 조건(관리자 등급)으로 수정
    return post.authorId === member.id || member.grade === 'VIP';
  }

  remove(member: Member, id: number): Post {
    const post = this.get(id);
    if (!this.canEdit(post, member)) {
      throw new ForbiddenError('삭제 권한이 없습니다');
    }
    post.status = 'DELETED';
    return post;
    // [BadCode][BLK-10] return 뒤의 감사 기록은 실행되지 않음
    this.audit.record({ actorId: member.id, action: 'POST_DELETE', target: `post:${post.id}` });
  }
}
