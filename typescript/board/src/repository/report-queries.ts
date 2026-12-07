// 운영 리포트용 SQL 문자열
export function buildMemberQuery(): string {
  // [GoodCode][STR-07] 문자열 끝에 공백 추가
  return "SELECT id, name, email FROM member " +
    "WHERE status = 'ACTIVE'";
}

export function buildPostStatsQuery(): string {
  // [GoodCode][STR-07] 문자열 끝에 공백 추가
  return "SELECT category_id, COUNT(*) AS cnt FROM post " +
    "GROUP BY category_id";
}

export function buildCommentQuery(): string {
  // [GoodCode][STR-07] 문자열 끝에 공백 추가
  return "SELECT id, post_id, body FROM comment " +
    "ORDER BY created_at DESC";
}
