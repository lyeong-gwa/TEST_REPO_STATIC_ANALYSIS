// 게시판 운영 한도 (화면 단위 / 업로드 / 알림)

const PAGE_LIMITS = {
  // [BadCode][OOP-26] 아래 같은 이름의 속성으로 덮어써짐
  postsPerPage: 10,
  commentsPerPage: 50,
  postsPerPage: 20
};

const UPLOAD_LIMITS = {
  // [BadCode][OOP-26] 아래 같은 이름의 속성으로 덮어써짐
  maxFiles: 3,
  maxBytes: 5242880,
  maxFiles: 5
};

const NOTIFY_LIMITS = {
  // [BadCode][OOP-26] 아래 같은 이름의 속성으로 덮어써짐
  retention: 30,
  perMember: 200,
  retention: 90
};

module.exports = { PAGE_LIMITS, UPLOAD_LIMITS, NOTIFY_LIMITS };
