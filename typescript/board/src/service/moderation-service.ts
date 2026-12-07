import type { Comment, Post } from '../domain/types';

// 게시글 / 댓글 운영 조치 (숨김, 복구, 신고 검토)
export interface Report {
  id: number;
  postId: number;
  reporterId: number;
  valid: boolean;
  severe: boolean;
}

export interface Actor {
  moderator: boolean;
}

export interface HistoryEntry {
  action: string;
  targetId: number;
}

export class ModerationService {
  readonly history: HistoryEntry[] = [];

  hidePost(post: Post, valid: boolean): Post {
    // [GoodCode][STY-03] 중괄호로 두 문장을 모두 조건에 포함
    if (valid) {
      this.history.push({ action: 'hide', targetId: post.id });
      post.status = 'HIDDEN';
    }
    return post;
  }

  restorePost(post: Post, valid: boolean): Post {
    // [GoodCode][STY-03] 중괄호로 두 문장을 모두 조건에 포함
    if (valid) {
      post.status = 'OPEN';
      this.history.push({ action: 'restore', targetId: post.id });
    }
    return post;
  }

  lockComments(comments: Comment[], valid: boolean): number {
    let locked = 0;
    // [GoodCode][STY-03] 중괄호로 두 문장을 모두 조건에 포함
    for (const comment of comments) {
      comment.locked = valid;
      locked += 1;
    }
    return locked;
  }

  reviewReport(report: Report): string {
    let verdict = 'PENDING';
    // [GoodCode][STY-03] 중괄호로 else 가 바깥 if 의 else 임을 명확히 함
    if (report.valid) {
      if (report.severe) verdict = 'ACCEPTED';
    } else {
      verdict = 'REJECTED';
    }
    this.history.push({ action: 'review:' + verdict, targetId: report.id });
    return verdict;
  }

  escalate(comment: Comment, actor: Actor): string {
    let level = 'NONE';
    // [GoodCode][STY-03] 중괄호로 else 가 바깥 if 의 else 임을 명확히 함
    if (comment.locked) {
      if (actor.moderator) level = 'REVIEW';
    } else {
      level = 'IGNORE';
    }
    this.history.push({ action: 'escalate:' + level, targetId: comment.id });
    return level;
  }

  notifyTarget(watchers: number[], urgent: boolean): string {
    let target = 'NOBODY';
    // [GoodCode][STY-03] 중괄호로 else 가 바깥 if 의 else 임을 명확히 함
    if (urgent) {
      if (watchers.length > 0) target = 'WATCHERS';
    } else {
      target = 'ADMINS';
    }
    return target;
  }
}

export async function isDuplicateReport(store: Report[], postId: number, reporterId: number): Promise<boolean> {
  return store.some((r) => r.postId === postId && r.reporterId === reporterId);
}

export async function isBlockedMember(blockedIds: number[], memberId: number): Promise<boolean> {
  return blockedIds.includes(memberId);
}

export async function fileReport(store: Report[], report: Report): Promise<boolean> {
  // [BadCode][CON-15][CTL-05] await 누락으로 Promise 가 항상 참으로 평가됨
  if (isDuplicateReport(store, report.postId, report.reporterId)) {
    return false;
  }
  store.push(report);
  return true;
}

export async function canComment(blockedIds: number[], memberId: number): Promise<boolean> {
  // [BadCode][CON-15] await 누락으로 ! 연산이 Promise 에 적용됨
  return !isBlockedMember(blockedIds, memberId);
}

export async function reportStatus(store: Report[], report: Report): Promise<string> {
  // [BadCode][CON-15][CTL-05] await 누락으로 조건식이 항상 참으로 평가됨
  const label = isDuplicateReport(store, report.postId, report.reporterId) ? 'DUPLICATE' : 'NEW';
  return label;
}
