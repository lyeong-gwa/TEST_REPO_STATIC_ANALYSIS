-- 게시글/댓글/첨부 조회 쿼리 모음 (PostRepository, CommentRepository, AttachmentRepository)

-- name: findPage (목록 화면, 공지 먼저)
SELECT l.post_id, l.category_code, l.title, l.author_nickname, l.view_count, l.comment_count, l.created_at
FROM v_post_list AS l
WHERE l.category_code = 'FREE'
ORDER BY l.notice DESC, l.created_at DESC
LIMIT 20 OFFSET 0;

-- name: findDetail (상세 화면)
SELECT p.id, p.title, p.content, p.status, p.view_count, p.like_count, p.tags, p.created_at,
       c.code AS category_code, m.nickname AS author_nickname
FROM posts AS p
JOIN categories AS c ON c.id = p.category_id
JOIN members AS m ON m.id = p.author_id
WHERE p.id = 2
  AND p.status = 'P';

-- name: findComments (상세 화면 댓글, 작성 순)
-- [GoodCode][SQL-03] 댓글-회원 조인의 모든 컬럼에 별칭 명시
SELECT cm.id, cm.body, m.nickname, cm.parent_id, cm.written_at
FROM comments AS cm
JOIN members AS m ON m.id = cm.author_id
WHERE cm.post_id = 2
  AND NOT cm.deleted
ORDER BY cm.written_at;

-- name: findAttachments (상세 화면 첨부 목록)
-- [GoodCode][SQL-06] 화면에 필요한 첨부 컬럼만 조회
SELECT a.id, a.original_name, a.size_bytes, a.content_type
FROM attachments AS a
WHERE a.post_id = 2
ORDER BY a.id;

-- name: findLatestPerCategory (메인 화면: 카테고리별 최신 글 1건)
-- [GoodCode][SQL-07] FROM 절 서브쿼리에 별칭(latest) 지정
SELECT latest.category_id, latest.post_id, latest.title
FROM (SELECT p.category_id, p.id AS post_id, p.title,
             row_number() OVER (PARTITION BY p.category_id ORDER BY p.created_at DESC) AS rn
      FROM posts AS p
      WHERE p.status = 'P') AS latest
WHERE latest.rn = 1
ORDER BY latest.category_id;

-- name: existsLike (좋아요 여부)
SELECT EXISTS (SELECT 1 FROM post_likes AS pl WHERE pl.post_id = 2 AND pl.member_id = 3) AS liked;
