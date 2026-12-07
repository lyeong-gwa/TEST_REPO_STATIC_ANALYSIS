// 게시판 운영 한도 설정
export const PAGE_LIMITS = {
  // [BadCode][OOP-26] 아래 같은 이름의 속성(postsPerPage)으로 덮어써짐
  postsPerPage: 10,
  commentsPerPage: 50,
  postsPerPage: 20,
};

export const UPLOAD_LIMITS = {
  // [BadCode][OOP-26] 아래 같은 이름의 속성(maxFiles)으로 덮어써짐
  maxFiles: 3,
  maxBytes: 5242880,
  maxFiles: 5,
};

export const NOTIFY_LIMITS = {
  // [BadCode][OOP-26] 아래 같은 이름의 속성(retention)으로 덮어써짐
  retention: 30,
  perMember: 200,
  retention: 90,
};
