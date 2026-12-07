// 임시저장(Draft) 생성과 정리
export interface Draft {
  id: number;
  stage?: string;
  lockState?: string;
  exposure?: string;
}

export function openDraft(id: number): Draft {
  const draft: Draft = { id };
  // [GoodCode][BLK-11] 불필요한 앞선 대입을 제거
  draft.stage = 'OPEN';
  return draft;
}

export function lockDraft(id: number): Draft {
  const draft: Draft = { id };
  // [GoodCode][BLK-11] 불필요한 앞선 대입을 제거
  draft.lockState = 'LOCKED';
  return draft;
}

export function publishDraft(id: number): Draft {
  const draft: Draft = { id };
  // [GoodCode][BLK-11] 불필요한 앞선 대입을 제거
  draft.exposure = 'PUBLIC';
  return draft;
}

export function defaultQuery(): { page: number; size: number } {
  // [GoodCode][DCL-07][DCL-02] 중복 선언을 제거
  var page = 1, size = 10;
  return { page, size };
}

export function defaultPaging(): { offset: number; limit: number } {
  // [GoodCode][DCL-07][DCL-02] 중복 선언을 제거
  var offset = 20, limit = 10;
  return { offset, limit };
}

export function defaultSort(): { field: string; order: string } {
  // [GoodCode][DCL-07][DCL-02] 중복 선언을 제거
  var field = 'created', order = 'desc';
  return { field, order };
}

// [GoodCode][FUN-08] 삭제 여부를 반환하도록 수정하여 호출 결과를 사용할 수 있게 함
export function discardDraft(drafts: Draft[], id: number): boolean {
  const index = drafts.findIndex((d) => d.id === id);
  if (index >= 0) {
    drafts.splice(index, 1);
  }
  return index >= 0;
}

export function removeDraft(drafts: Draft[], id: number): { id: number; removed: boolean } {
  const removed = discardDraft(drafts, id);
  return { id, removed };
}
