-- [일회성] 2025-11 구 커뮤니티 회원 이관
-- 운영 반영 완료 (2025-11-03). 이력 보관용이며 run_all.sh 는 이 폴더를 실행하지 않는다. 재실행 금지.
-- 구 시스템 비밀번호는 이관하지 않고 임시 해시를 넣은 뒤 첫 로그인 때 재설정하게 했다.

-- [GoodCode][SQL-01] 컬럼 8개에 값 8개 (active 컬럼 추가)
INSERT INTO members (login_id, nickname, email, password_hash, role, active, created_at, updated_at)
VALUES ('legacy01', '구회원01', 'legacy01@example.com', '0000000000000000000000000000000000000000000000000000000000000000', 'USER', TRUE, now(), now());

-- [GoodCode][SQL-01] 컬럼 5개에 값 5개
INSERT INTO audit_events (actor_id, action, target, client_ip, occurred_at)
VALUES (1, 'MEMBER_IMPORT', 'member:legacy01', NULL, now());

-- 이관 결과 확인 1: 이관 회원 목록
-- [GoodCode][SQL-02] 서브쿼리 안쪽 별칭을 src 로 구분
SELECT imported.login_id, imported.email
FROM (SELECT src.login_id, src.email, src.created_at
      FROM members AS src
      WHERE src.login_id LIKE 'legacy%') AS imported
ORDER BY imported.created_at;

-- 이관 결과 확인 2: 감사 로그 기록 여부
-- [GoodCode][SQL-02] 회원은 m, 감사 로그는 e
SELECT m.login_id, e.action, e.occurred_at
FROM members AS m
JOIN audit_events AS e ON e.target = 'member:' || m.login_id
WHERE e.action = 'MEMBER_IMPORT';
