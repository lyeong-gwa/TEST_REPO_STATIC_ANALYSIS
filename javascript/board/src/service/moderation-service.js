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
  // [GoodCode][CON-15][CTL-05] await 로 결과를 기다림
  if (await isDuplicateReport(store, report.postId, report.reporterId)) {
    return false;
  }
  store.push(report);
  return true;
}

async function canComment(blockedIds, memberId) {
  // [GoodCode][CON-15] await 로 결과를 기다린 뒤 부정
  return !await isBlockedMember(blockedIds, memberId);
}

async function reportStatus(store, report) {
  // [GoodCode][CON-15][CTL-05] await 로 결과를 기다림
  const label = await isDuplicateReport(store, report.postId, report.reporterId) ? 'DUPLICATE' : 'NEW';
  return label;
}

class ModerationService {
  constructor() {
    this.history = [];
  }

  hide(post, actor) {
    if (actor.admin) {
      this.history.push({ action: 'hide', postId: post.id });
      // [GoodCode][STY-03] 중괄호로 두 문장을 모두 조건에 포함
      post.hidden = true;
    }
    return post;
  }

  restore(post, actor) {
    if (actor.admin) {
      post.hidden = false;
      // [GoodCode][STY-03] 중괄호로 두 문장을 모두 조건에 포함
      this.history.push({ action: 'restore', postId: post.id });
    }
    return post;
  }

  lockComments(comments) {
    let locked = 0;
    for (const comment of comments) {
      comment.locked = true;
      // [GoodCode][STY-03] 중괄호로 두 문장을 모두 반복에 포함
      locked += 1;
    }
    return locked;
  }

  review(report, actor) {
    let verdict = 'PENDING';
    if (actor.admin) {
      if (report.valid) {
        verdict = 'ACCEPTED';
      }
    } else {
      // [GoodCode][STY-03] 중괄호로 바깥 if 의 else 임을 명확히 함
      verdict = 'REJECTED';
    }
    this.history.push({ action: 'review', reportId: report.id, verdict });
    return verdict;
  }

  escalate(comment, actor) {
    let level = 'NONE';
    if (comment.reported) {
      if (actor.moderator) {
        level = 'REVIEW';
      }
    } else {
      // [GoodCode][STY-03] 중괄호로 바깥 if 의 else 임을 명확히 함
      level = 'IGNORE';
    }
    this.history.push({ action: 'escalate', commentId: comment.id, level });
    return level;
  }

  noticeTarget(post, watchers) {
    let target = 'NOBODY';
    if (post.author) {
      if (watchers.length > 0) {
        target = 'WATCHERS';
      }
    } else {
      // [GoodCode][STY-03] 중괄호로 바깥 if 의 else 임을 명확히 함
      target = 'ADMINS';
    }
    return target;
  }
}

module.exports = { ModerationService, fileReport, canComment, reportStatus };
