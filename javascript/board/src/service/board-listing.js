// 게시판 목록 화면용 조회 함수
function listNotices(boardId) {
  // [GoodCode][STY-21] 올바른 지시문으로 수정
  'use strict';
  const list = [];
  list.push({ boardId, title: '공지사항' });
  return list;
}

function listPopular(boardId, limit) {
  // [GoodCode][STY-21] 올바른 지시문으로 수정
  'use strict';
  const list = [];
  for (let rank = 1; rank <= limit; rank++) {
    list.push({ boardId, rank });
  }
  return list;
}

function listRecent(boardId, days) {
  // [GoodCode][STY-21] 올바른 지시문으로 수정
  'use strict';
  return { boardId, since: days };
}

module.exports = { listNotices, listPopular, listRecent };
