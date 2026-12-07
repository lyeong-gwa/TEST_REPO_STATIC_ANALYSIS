-- [일회성] 2025-11 구 커뮤니티 회원 이관
-- 운영 반영 완료 (2025-11-03). 이력 보관용이며 run_all.sh 는 이 폴더를 실행하지 않는다. 재실행 금지.
-- 구 시스템 비밀번호는 이관하지 않고 임시 해시를 넣은 뒤 첫 로그인 때 재설정하게 했다.

-- [BadCode][SQL-01] 컬럼 7개에 값 8개 (active 컬럼 누락)
INSERT INTO members (login_id, nickname, email, password_hash, role, created_at, updated_at)
VALUES ('legacy01', '구회원01', 'legacy01@example.com', '0000000000000000000000000000000000000000000000000000000000000000', 'USER', TRUE, now(), now());

-- [BadCode][SQL-01] 컬럼 5개에 값 4개 (occurred_at 값 누락)
INSERT INTO audit_events (actor_id, action, target, client_ip, occurred_at)
VALUES (1, 'MEMBER_IMPORT', 'member:legacy01', NULL);

-- 이관 결과 확인 1: 이관 회원 목록
-- [BadCode][SQL-02] 메인쿼리와 서브쿼리에 같은 별칭 m 사용
SELECT m.login_id, m.email
FROM (SELECT m.login_id, m.email, m.created_at
      FROM members AS m
      WHERE m.login_id LIKE 'legacy%') AS m
ORDER BY m.created_at;

-- 이관 결과 확인 2: 감사 로그 기록 여부
-- [BadCode][SQL-02] 회원과 감사 로그에 같은 별칭 m 사용
SELECT m.login_id, m.action, m.occurred_at
FROM members AS m
JOIN audit_events AS m ON m.target = 'member:' || m.login_id
WHERE m.action = 'MEMBER_IMPORT';
