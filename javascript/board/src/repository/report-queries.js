// 통계/관리자 화면에서 사용하는 조회 SQL 조립

function buildMemberQuery() {
  // [GoodCode][STR-07] 문자열 끝에 공백 추가
  return "SELECT id, nickname, email FROM member " +
    "WHERE status = 'ACTIVE'";
}

function buildPostStatsQuery() {
  // [GoodCode][STR-07] 문자열 끝에 공백 추가
  return "SELECT category_id, COUNT(*) AS cnt FROM post " +
    "GROUP BY category_id";
}

function buildCommentQuery() {
  // [GoodCode][STR-07] 문자열 끝에 공백 추가
  return "SELECT id, post_id, body FROM comment " +
    "ORDER BY created_at DESC";
}

module.exports = { buildMemberQuery, buildPostStatsQuery, buildCommentQuery };
