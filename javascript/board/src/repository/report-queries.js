// 통계/관리자 화면에서 사용하는 조회 SQL 조립

function buildMemberQuery() {
  // [BadCode][STR-07] 'member' 뒤에 공백이 없어 WHERE 와 붙음
  return "SELECT id, nickname, email FROM member" +
    "WHERE status = 'ACTIVE'";
}

function buildPostStatsQuery() {
  // [BadCode][STR-07] 'post' 뒤에 공백이 없어 GROUP 과 붙음
  return "SELECT category_id, COUNT(*) AS cnt FROM post" +
    "GROUP BY category_id";
}

function buildCommentQuery() {
  // [BadCode][STR-07] 'comment' 뒤에 공백이 없어 ORDER 와 붙음
  return "SELECT id, post_id, body FROM comment" +
    "ORDER BY created_at DESC";
}

module.exports = { buildMemberQuery, buildPostStatsQuery, buildCommentQuery };
