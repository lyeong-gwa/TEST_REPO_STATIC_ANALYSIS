-- 화면/리포트용 뷰

-- 게시글 목록 화면: 게시 상태(P) 글만, 카테고리/작성자/댓글 수 포함
-- [BadCode][SQL-03] 조인 쿼리의 컬럼에 별칭 누락 (title, nickname, view_count ...)
CREATE VIEW v_post_list AS
SELECT p.id AS post_id,
       c.code AS category_code,
       title,
       nickname AS author_nickname,
       view_count,
       like_count,
       notice,
       p.created_at,
       (SELECT COUNT(cm.id) FROM comments AS cm WHERE cm.post_id = p.id AND NOT cm.deleted) AS comment_count
FROM posts AS p
JOIN categories AS c ON c.id = p.category_id
JOIN members AS m ON m.id = p.author_id
WHERE p.status = 'P';

-- 회원 활동 요약 (활성 회원만)
CREATE VIEW v_member_activity AS
SELECT m.id AS member_id,
       m.login_id,
       m.nickname,
       (SELECT COUNT(p.id) FROM posts AS p WHERE p.author_id = m.id AND p.status <> 'D') AS post_count,
       (SELECT COUNT(cm.id) FROM comments AS cm WHERE cm.author_id = m.id AND NOT cm.deleted) AS comment_count
FROM members AS m
WHERE m.active;
