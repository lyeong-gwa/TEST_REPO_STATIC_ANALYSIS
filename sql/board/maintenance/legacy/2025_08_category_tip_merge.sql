-- [일회성] 2025-08 'TIP' 카테고리 신설과 질문 게시판의 팁 글 이동
-- 운영 반영 완료 (2025-08-21). 이력 보관용이며 run_all.sh 는 이 폴더를 실행하지 않는다. 재실행 금지.

-- [BadCode][SQL-01] 컬럼 4개에 값 3개 (writable 값 누락)
INSERT INTO categories (code, name, sort_order, writable)
VALUES ('TIP', '팁과 노하우', 4);

UPDATE posts AS p
SET category_id = (SELECT t.id FROM categories AS t WHERE t.code = 'TIP'),
    updated_at = now()
WHERE p.category_id = (SELECT q.id FROM categories AS q WHERE q.code = 'QNA')
  AND p.tags LIKE '%팁%';

-- 이동 결과 확인
-- [BadCode][SQL-02] 같은 FROM 절에서 별칭 c 를 두 테이블에 사용
SELECT c.code, COUNT(c.id) AS moved_count
FROM categories AS c
JOIN posts AS c ON c.category_id = c.id
WHERE c.code = 'TIP'
GROUP BY c.code;

INSERT INTO audit_events (actor_id, action, target, client_ip, occurred_at)
VALUES (1, 'CATEGORY_MERGE', 'categories:TIP', NULL, now());
