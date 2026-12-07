// 게시판 목록 조회 (공지, 인기, 최근)
export interface ListEntry {
  boardId: number;
  title?: string;
  rank?: number;
}

export function listNotices(boardId: number): ListEntry[] {
  // [BadCode][STY-21] 알 수 없는 지시문 (use strict 오타)
  'use strcit';
  const list: ListEntry[] = [];
  list.push({ boardId, title: '공지사항' });
  return list;
}

export function listPopular(boardId: number, limit: number): ListEntry[] {
  // [BadCode][STY-21] 알 수 없는 지시문 (use strict 오타)
  'use stict';
  const list: ListEntry[] = [];
  for (let rank = 1; rank <= limit; rank++) {
    list.push({ boardId, rank });
  }
  return list;
}

export function listRecent(boardId: number, days: number): { boardId: number; since: number } {
  // [BadCode][STY-21] 알 수 없는 지시문 (use strict 오타)
  'use strct';
  return { boardId, since: days };
}
