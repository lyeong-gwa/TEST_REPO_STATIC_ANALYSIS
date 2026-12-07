// 임시저장(Draft) 생성과 정리
export interface Draft {
  id: number;
  stage?: string;
  lockState?: string;
  exposure?: string;
}

export function openDraft(id: number): Draft {
  const draft: Draft = { id };
  // [BadCode][BLK-11] 바로 아래 대입에 항상 덮어써지므로 필요 없는 속성 대입
  draft.stage = 'WRITING';
  draft.stage = 'OPEN';
  return draft;
}

export function lockDraft(id: number): Draft {
  const draft: Draft = { id };
  // [BadCode][BLK-11] 바로 아래 대입에 항상 덮어써지므로 필요 없는 속성 대입
  draft.lockState = 'FREE';
  draft.lockState = 'LOCKED';
  return draft;
}

export function publishDraft(id: number): Draft {
  const draft: Draft = { id };
  // [BadCode][BLK-11] 바로 아래 대입에 항상 덮어써지므로 필요 없는 속성 대입
  draft.exposure = 'PRIVATE';
  draft.exposure = 'PUBLIC';
  return draft;
}

export function defaultQuery(): { page: number; size: number } {
  // [BadCode][DCL-07][DCL-02] page 변수를 두 번 선언·초기화 (앞선 초기화는 무시됨)
  var page = 0, size = 10, page = 1;
  return { page, size };
}

export function defaultPaging(): { offset: number; limit: number } {
  // [BadCode][DCL-07][DCL-02] offset 변수를 두 번 선언·초기화 (앞선 초기화는 무시됨)
  var offset = 0, limit = 10, offset = 20;
  return { offset, limit };
}

export function defaultSort(): { field: string; order: string } {
  // [BadCode][DCL-07][DCL-02] order 변수를 두 번 선언·초기화 (앞선 초기화는 무시됨)
  var field = 'created', order = '', order = 'desc';
  return { field, order };
}

export function discardDraft(drafts: Draft[], id: number): void {
  const index = drafts.findIndex((d) => d.id === id);
  if (index >= 0) {
    drafts.splice(index, 1);
  }
}

export function removeDraft(drafts: Draft[], id: number): { id: number; removed: boolean } {
  // [BadCode][FUN-08] 반환값이 없는 함수의 결과를 변수에 저장해 사용
  const removed = discardDraft(drafts, id);
  return { id, removed };
}
