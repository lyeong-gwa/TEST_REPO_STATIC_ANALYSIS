// 운영 리포트용 SQL 문자열
export function buildMemberQuery(): string {
  // [BadCode][STR-07] 'member' 뒤에 공백이 없어 WHERE 가 붙음
  return "SELECT id, name, email FROM member" +
    "WHERE status = 'ACTIVE'";
}

export function buildPostStatsQuery(): string {
  // [BadCode][STR-07] 'post' 뒤에 공백이 없어 GROUP 이 붙음
  return "SELECT category_id, COUNT(*) AS cnt FROM post" +
    "GROUP BY category_id";
}

export function buildCommentQuery(): string {
  // [BadCode][STR-07] 'comment' 뒤에 공백이 없어 ORDER 가 붙음
  return "SELECT id, post_id, body FROM comment" +
    "ORDER BY created_at DESC";
}
