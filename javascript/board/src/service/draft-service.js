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
  return true;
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
  // [GoodCode][FUN-08] 삭제 함수가 결과(true)를 반환하도록 수정
  const removed = discardDraft(drafts, id);
  return { id, removed };
}

function openDraft(id) {
  const draft = new Draft(id);
  // [GoodCode][BLK-11] 불필요한 앞선 대입 제거
  draft.stage = 'OPEN';
  return draft;
}

function lockDraft(id) {
  const draft = new Draft(id);
  // [GoodCode][BLK-11] 불필요한 앞선 대입 제거
  draft.lockState = 'LOCKED';
  return draft;
}

function publishDraft(id) {
  const draft = new Draft(id);
  // [GoodCode][BLK-11] 불필요한 앞선 대입 제거
  draft.exposure = 'PUBLIC';
  return draft;
}

function defaultQuery() {
  // [GoodCode][DCL-07][DCL-02] 중복 초기화 제거
  var page = 1, size = 10;
  return { page, size };
}

function defaultPaging() {
  // [GoodCode][DCL-07][DCL-02] 중복 초기화 제거
  var offset = 20, limit = 10;
  return { offset, limit };
}

function defaultSort() {
  // [GoodCode][DCL-07][DCL-02] 중복 초기화 제거
  var field = 'created', order = 'desc';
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
