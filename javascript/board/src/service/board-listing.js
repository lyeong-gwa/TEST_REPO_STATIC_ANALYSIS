// 게시판 목록 화면용 조회 함수
function listNotices(boardId) {
  // [BadCode][STY-21] 알 수 없는 지시문 (use strict 오타라 strict 모드가 적용되지 않음)
  'use strcit';
  const list = [];
  list.push({ boardId, title: '공지사항' });
  return list;
}

function listPopular(boardId, limit) {
  // [BadCode][STY-21] 알 수 없는 지시문 (use strict 오타라 strict 모드가 적용되지 않음)
  'use stict';
  const list = [];
  for (let rank = 1; rank <= limit; rank++) {
    list.push({ boardId, rank });
  }
  return list;
}

function listRecent(boardId, days) {
  // [BadCode][STY-21] 알 수 없는 지시문 (use strict 오타라 strict 모드가 적용되지 않음)
  'use strct';
  return { boardId, since: days };
}

module.exports = { listNotices, listPopular, listRecent };
