-- 관리자 리포트 쿼리 (관리자 화면 / 월간 보고서 export)

-- name: categorySummary (카테고리별 글 수와 조회수)
-- [GoodCode][SQL-03] 조인의 모든 컬럼에 별칭 명시
SELECT c.code, c.name, COUNT(p.id) AS post_count, COALESCE(SUM(p.view_count), 0) AS total_views
FROM categories AS c
LEFT JOIN posts AS p ON p.category_id = c.id AND p.status <> 'D'
GROUP BY c.code, c.name, c.sort_order
ORDER BY c.sort_order;

-- name: activeAuthors (게시 글 2건 이상 작성자)
-- [GoodCode][SQL-07] 작성자별 집계 서브쿼리에 별칭(authored) 지정
SELECT authored.author_id, authored.post_count
FROM (SELECT p.author_id, COUNT(p.id) AS post_count
      FROM posts AS p
      WHERE p.status = 'P'
      GROUP BY p.author_id) AS authored
WHERE authored.post_count >= 2
ORDER BY authored.post_count DESC, authored.author_id;

-- name: noticeExport (공지 목록 export)
-- [GoodCode][SQL-06] export 에 쓰는 컬럼만 조회
SELECT l.post_id, l.title, l.author_nickname, l.view_count, l.created_at
FROM v_post_list AS l
WHERE l.notice
ORDER BY l.created_at DESC;

-- name: reportedPosts (신고 검토 대기)
SELECT p.id, p.title, p.status, m.login_id AS author_login, COUNT(r.id) AS report_count
FROM posts AS p
JOIN members AS m ON m.id = p.author_id
JOIN post_reports AS r ON r.post_id = p.id
GROUP BY p.id, p.title, p.status, m.login_id
ORDER BY COUNT(r.id) DESC, p.id;

-- name: recentAudit (감사 로그)
SELECT e.occurred_at, e.action, e.target, e.client_ip, COALESCE(m.login_id, 'system') AS actor
FROM audit_events AS e
LEFT JOIN members AS m ON m.id = e.actor_id
ORDER BY e.occurred_at DESC
LIMIT 50;

-- name: dailyStats (일별 통계)
SELECT s.stat_date, c.code, s.post_count, s.view_sum, s.like_sum
FROM daily_post_stats AS s
JOIN categories AS c ON c.id = s.category_id
ORDER BY s.stat_date, c.code;

-- name: storageByCategory (카테고리별 첨부 용량)
SELECT c.code, COUNT(a.id) AS file_count, COALESCE(SUM(a.size_bytes), 0) AS total_bytes
FROM categories AS c
LEFT JOIN posts AS p ON p.category_id = c.id
LEFT JOIN attachments AS a ON a.post_id = p.id
GROUP BY c.code, c.sort_order
ORDER BY c.sort_order;
