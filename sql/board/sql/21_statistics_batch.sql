-- 통계 배치 (야간 배치 다음에 실행)
-- 최근 90일 일별 게시 통계와 검색어 집계를 다시 계산한다.

BEGIN;

-- [GoodCode][SQL-04] 다시 계산할 최근 90일 구간만 삭제
DELETE FROM daily_post_stats AS d
WHERE d.stat_date >= CAST(now() AS date) - 90;

-- [GoodCode][SQL-05] 대상 컬럼을 명시한 INSERT ... SELECT
INSERT INTO daily_post_stats (stat_date, category_id, post_count, view_sum, like_sum)
SELECT CAST(p.created_at AS date), p.category_id, COUNT(p.id), SUM(p.view_count), SUM(p.like_count)
FROM posts AS p
WHERE p.status <> 'D'
  AND p.created_at >= CAST(now() AS date) - 90
GROUP BY CAST(p.created_at AS date), p.category_id;

-- [GoodCode][SQL-04] 검색 로그에 있는 키워드의 집계만 삭제
DELETE FROM search_keyword_stats AS k
WHERE k.keyword IN (SELECT l.keyword FROM search_logs AS l);

INSERT INTO search_keyword_stats (keyword, hit_count, last_searched_at)
SELECT l.keyword, COUNT(l.id), MAX(l.searched_at)
FROM search_logs AS l
GROUP BY l.keyword;

INSERT INTO audit_events (actor_id, action, target, client_ip, occurred_at)
VALUES (NULL, 'BATCH_STATISTICS', 'daily_post_stats,search_keyword_stats', NULL, now());

COMMIT;
