-- 야간 배치 (매일 03:00, cron 에서 psql -f 로 실행)
-- 1) 로그인 실패 횟수 초기화  2) 장기 미접속 회원 휴면  3) 신고 누적 글 숨김 + 작성자 알림
-- 4) 오래된 읽은 알림 정리  5) 배치 실행 감사 로그

BEGIN;

-- [GoodCode][SQL-04] 실패 횟수가 남아 있는 회원만 초기화
UPDATE members AS m
SET failed_login_count = 0
WHERE m.failed_login_count > 0;

UPDATE members AS m
SET active = FALSE,
    updated_at = now()
WHERE m.active
  AND m.last_login_at < now() - INTERVAL '365 days';

UPDATE posts AS p
SET status = 'H',
    updated_at = now()
WHERE p.status = 'P'
  AND p.id IN (SELECT r.post_id
               FROM post_reports AS r
               GROUP BY r.post_id
               HAVING COUNT(r.id) >= 3);

INSERT INTO notifications (member_id, post_id, kind, message, read_at, created_at)
SELECT p.author_id, p.id, 'POST_HIDDEN', '신고 누적으로 글이 숨김 처리되었습니다.', NULL, now()
FROM posts AS p
WHERE p.status = 'H'
  AND NOT EXISTS (SELECT 1
                  FROM notifications AS n
                  WHERE n.post_id = p.id
                    AND n.kind = 'POST_HIDDEN');

DELETE FROM notifications AS n
WHERE n.read_at IS NOT NULL
  AND n.created_at < now() - INTERVAL '30 days';

-- [GoodCode][SQL-05] 컬럼 목록을 명시한 감사 로그 INSERT
INSERT INTO audit_events (actor_id, action, target, client_ip, occurred_at)
VALUES (NULL, 'BATCH_NIGHTLY', 'members,posts,notifications', NULL, now());

COMMIT;
