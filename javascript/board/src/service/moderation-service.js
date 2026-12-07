// 게시글/댓글 신고 처리와 운영자 조치 이력

async function loadReports(store, postId) {
  return store.filter(entry => entry.postId === postId);
}

async function loadBlockedIds(blockedIds) {
  return Array.from(blockedIds);
}

async function isDuplicateReport(store, postId, reporterId) {
  const reports = await loadReports(store, postId);
  return reports.some(entry => entry.reporterId === reporterId);
}

async function isBlockedMember(blockedIds, memberId) {
  const ids = await loadBlockedIds(blockedIds);
  return ids.includes(memberId);
}

async function fileReport(store, report) {
  // [BadCode][CON-15][CTL-05] await 누락으로 Promise 가 항상 참으로 평가됨
  if (isDuplicateReport(store, report.postId, report.reporterId)) {
    return false;
  }
  store.push(report);
  return true;
}

async function canComment(blockedIds, memberId) {
  // [BadCode][CON-15] await 누락으로 ! 연산이 Promise 에 적용됨
  return !isBlockedMember(blockedIds, memberId);
}

async function reportStatus(store, report) {
  // [BadCode][CON-15][CTL-05] await 누락으로 조건식이 항상 참으로 평가됨
  const label = isDuplicateReport(store, report.postId, report.reporterId) ? 'DUPLICATE' : 'NEW';
  return label;
}

class ModerationService {
  constructor() {
    this.history = [];
  }

  hide(post, actor) {
    if (actor.admin)
      this.history.push({ action: 'hide', postId: post.id });
      // [BadCode][STY-03] 들여쓰기는 조건에 속한 것처럼 보이나 항상 실행됨
      post.hidden = true;
    return post;
  }

  restore(post, actor) {
    if (actor.admin)
      post.hidden = false;
      // [BadCode][STY-03] 들여쓰기는 조건에 속한 것처럼 보이나 항상 실행됨
      this.history.push({ action: 'restore', postId: post.id });
    return post;
  }

  lockComments(comments) {
    let locked = 0;
    for (const comment of comments)
      comment.locked = true;
      // [BadCode][STY-03] 들여쓰기는 반복에 속한 것처럼 보이나 한 번만 실행됨
      locked += 1;
    return locked;
  }

  review(report, actor) {
    let verdict = 'PENDING';
    if (actor.admin)
      if (report.valid) verdict = 'ACCEPTED';
    // [BadCode][STY-03] 들여쓰기는 바깥 if 의 else 처럼 보이나 안쪽 if 에 연결됨
    else verdict = 'REJECTED';
    this.history.push({ action: 'review', reportId: report.id, verdict });
    return verdict;
  }

  escalate(comment, actor) {
    let level = 'NONE';
    if (comment.reported)
      if (actor.moderator) level = 'REVIEW';
    // [BadCode][STY-03] 들여쓰기는 바깥 if 의 else 처럼 보이나 안쪽 if 에 연결됨
    else level = 'IGNORE';
    this.history.push({ action: 'escalate', commentId: comment.id, level });
    return level;
  }

  noticeTarget(post, watchers) {
    let target = 'NOBODY';
    if (post.author)
      if (watchers.length > 0) target = 'WATCHERS';
    // [BadCode][STY-03] 들여쓰기는 바깥 if 의 else 처럼 보이나 안쪽 if 에 연결됨
    else target = 'ADMINS';
    return target;
  }
}

module.exports = { ModerationService, fileReport, canComment, reportStatus };
