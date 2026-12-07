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