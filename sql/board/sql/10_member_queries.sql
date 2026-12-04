-- 회원 조회 쿼리 모음 (애플리케이션 MemberRepository 와 같은 쿼리, 예시 파라미터는 리터럴로 둔다)

-- name: findActiveByLoginId (로그인)
-- [GoodCode][SQL-06] 로그인에 필요한 컬럼만 조회
SELECT m.id, m.login_id, m.nickname, m.password_hash, m.role, m.failed_login_count
FROM members AS m
WHERE m.login_id = 'user1'
  AND m.active;

-- name: existsByLoginIdOrEmail (가입 중복 확인)
SELECT COUNT(m.id) AS duplicate_count
FROM members AS m
WHERE m.login_id = 'newbie'
   OR m.email = 'newbie@example.com';

-- name: findProfile (내 정보 화면)
SELECT a.member_id, a.nickname, a.post_count, a.comment_count
FROM v_member_activity AS a
WHERE a.login_id = 'user1';

-- name: findPostsByAuthor (내가 쓴 글)
SELECT p.id, c.name AS category_name, p.title, p.status, p.view_count, p.created_at
FROM posts AS p
JOIN categories AS c ON c.id = p.category_id
WHERE p.author_id = 2
  AND p.status <> 'D'
ORDER BY p.created_at DESC;

-- name: findUnreadNotifications (알림 목록)
SELECT n.id, n.kind, n.message, n.post_id, n.created_at
FROM notifications AS n
WHERE n.member_id = 3
  AND n.read_at IS NULL
ORDER BY n.created_at DESC;

-- name: findLikedPosts (좋아요 한 글)
SELECT p.id, p.title, l.liked_at
FROM post_likes AS l
JOIN posts AS p ON p.id = l.post_id
WHERE l.member_id = 1
  AND p.status = 'P'
ORDER BY l.liked_at DESC;
