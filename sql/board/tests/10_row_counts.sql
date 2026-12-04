-- 행 수 검증: 스키마 + 기본 데이터 + 야간 배치 + 통계 배치를 실행한 뒤의 상태

SELECT assert_row_count('categories seeded', (SELECT COUNT(c.id) FROM categories AS c), 4);
SELECT assert_row_count('members seeded', (SELECT COUNT(m.id) FROM members AS m), 5);
SELECT assert_row_count('members active after dormancy batch', (SELECT COUNT(m.id) FROM members AS m WHERE m.active), 3);
SELECT assert_row_count('failed login counts reset', (SELECT COALESCE(SUM(m.failed_login_count), 0) FROM members AS m), 0);
SELECT assert_row_count('posts seeded', (SELECT COUNT(p.id) FROM posts AS p), 8);
SELECT assert_row_count('posts published', (SELECT COUNT(p.id) FROM posts AS p WHERE p.status = 'P'), 5);
SELECT assert_row_count('posts hidden after report batch', (SELECT COUNT(p.id) FROM posts AS p WHERE p.status = 'H'), 2);
SELECT assert_row_count('posts deleted', (SELECT COUNT(p.id) FROM posts AS p WHERE p.status = 'D'), 1);
SELECT assert_row_count('v_post_list rows', (SELECT COUNT(l.post_id) FROM v_post_list AS l), 5);
SELECT assert_row_count('v_member_activity rows', (SELECT COUNT(a.member_id) FROM v_member_activity AS a), 3);
SELECT assert_row_count('comments visible', (SELECT COUNT(cm.id) FROM comments AS cm WHERE NOT cm.deleted), 7);
SELECT assert_row_count('attachments', (SELECT COUNT(a.id) FROM attachments AS a), 3);
SELECT assert_row_count('post likes', (SELECT COUNT(pl.post_id) FROM post_likes AS pl), 5);
SELECT assert_row_count('post reports', (SELECT COUNT(r.id) FROM post_reports AS r), 4);
SELECT assert_row_count('notifications after cleanup', (SELECT COUNT(n.id) FROM notifications AS n), 5);
SELECT assert_row_count('post hidden notifications', (SELECT COUNT(n.id) FROM notifications AS n WHERE n.kind = 'POST_HIDDEN'), 2);
SELECT assert_row_count('audit events', (SELECT COUNT(e.id) FROM audit_events AS e), 5);
SELECT assert_row_count('daily stats rows', (SELECT COUNT(s.stat_date) FROM daily_post_stats AS s), 7);
SELECT assert_row_count('daily stats post total', (SELECT COALESCE(SUM(s.post_count), 0) FROM daily_post_stats AS s), 7);
SELECT assert_row_count('search logs', (SELECT COUNT(l.id) FROM search_logs AS l), 7);
SELECT assert_row_count('search keyword stats rows', (SELECT COUNT(k.keyword) FROM search_keyword_stats AS k), 4);
SELECT assert_row_count('spring keyword hits', (SELECT COALESCE(SUM(k.hit_count), 0) FROM search_keyword_stats AS k WHERE k.keyword = 'spring'), 3);
