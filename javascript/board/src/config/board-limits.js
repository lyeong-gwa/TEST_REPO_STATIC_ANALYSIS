// 게시판 운영 한도 (화면 단위 / 업로드 / 알림)

const PAGE_LIMITS = {
  commentsPerPage: 50,
  // [GoodCode][OOP-26] 중복 속성을 제거하고 최종 값만 남김
  postsPerPage: 20
};

const UPLOAD_LIMITS = {
  maxBytes: 5242880,
  // [GoodCode][OOP-26] 중복 속성을 제거하고 최종 값만 남김
  maxFiles: 5
};

const NOTIFY_LIMITS = {
  perMember: 200,
  // [GoodCode][OOP-26] 중복 속성을 제거하고 최종 값만 남김
  retention: 90
};

module.exports = { PAGE_LIMITS, UPLOAD_LIMITS, NOTIFY_LIMITS };
