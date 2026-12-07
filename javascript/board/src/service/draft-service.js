// 임시저장 글 관리
class Draft {
  constructor(id) {
    this.id = id;
  }
}

function persistDraft(drafts, draft) {
  drafts.push(draft);
  return true;
}

function archiveDraft(archive, draft) {
  archive.push(draft);
  return true;
}

function discardDraft(drafts, id) {
  const index = drafts.findIndex(item => item.id === id);
  drafts.splice(index, 1);
}

function submitDraft(drafts, draft) {
  const saved = persistDraft(drafts, draft);
  return { draft, saved };
}

function shelveDraft(archive, draft) {
  const shelved = archiveDraft(archive, draft);
  return { draft, shelved };
}

function removeDraft(drafts, id) {
  // [BadCode][FUN-08] 반환 값이 없는 함수의 결과를 사용
  const removed = discardDraft(drafts, id);
  return { id, removed };
}

function openDraft(id) {
  const draft = new Draft(id);
  // [BadCode][BLK-11] 바로 아래 대입이 항상 덮어쓰므로 필요 없는 속성 대입
  draft.stage = 'WRITING';
  draft.stage = 'OPEN';
  return draft;
}

function lockDraft(id) {
  const draft = new Draft(id);
  // [BadCode][BLK-11] 바로 아래 대입이 항상 덮어쓰므로 필요 없는 속성 대입
  draft.lockState = 'FREE';
  draft.lockState = 'LOCKED';
  return draft;
}

function publishDraft(id) {
  const draft = new Draft(id);
  // [BadCode][BLK-11] 바로 아래 대입이 항상 덮어쓰므로 필요 없는 속성 대입
  draft.exposure = 'PRIVATE';
  draft.exposure = 'PUBLIC';
  return draft;
}

function defaultQuery() {
  // [BadCode][DCL-07][DCL-02] page 를 두 번 초기화 (앞의 초기화가 무시됨)
  var page = 0, size = 10, page = 1;
  return { page, size };
}

function defaultPaging() {
  // [BadCode][DCL-07][DCL-02] offset 을 두 번 초기화 (앞의 초기화가 무시됨)
  var offset = 0, limit = 10, offset = 20;
  return { offset, limit };
}

function defaultSort() {
  // [BadCode][DCL-07][DCL-02] order 를 두 번 초기화 (앞의 초기화가 무시됨)
  var field = 'created', order = '', order = 'desc';
  return { field, order };
}

module.exports = {
  persistDraft,
  archiveDraft,
  discardDraft,
  submitDraft,
  shelveDraft,
  removeDraft,
  openDraft,
  lockDraft,
  publishDraft,
  defaultQuery,
  defaultPaging,
  defaultSort
};
