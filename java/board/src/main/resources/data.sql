INSERT INTO categories (code, name, sort_order, writable) VALUES ('NOTICE', '공지사항', 1, TRUE);
INSERT INTO categories (code, name, sort_order, writable) VALUES ('FREE', '자유게시판', 2, TRUE);
INSERT INTO categories (code, name, sort_order, writable) VALUES ('QNA', '질문과 답변', 3, TRUE);
INSERT INTO categories (code, name, sort_order, writable) VALUES ('ARCHIVE', '보관함', 9, FALSE);

-- 비밀번호: admin / admin1234!, user1 / user1234!, user2 / user1234!
INSERT INTO members (login_id, nickname, email, password_hash, role, active, created_at, updated_at)
VALUES ('admin', '관리자', 'admin@example.com', '7ea7ff28b10ad6b735bb4fb5b3144b174c2bd449cdddc9cc6b5666734da4cc41', 'ADMIN', TRUE, TIMESTAMP '2026-11-01 09:00:00', TIMESTAMP '2026-11-01 09:00:00');
INSERT INTO members (login_id, nickname, email, password_hash, role, active, created_at, updated_at)
VALUES ('user1', '김철수', 'chulsoo@example.com', 'da8fbbd035ca784e2685a22f2a78321eeea5b9a2a5a99a453452bf02292653c2', 'USER', TRUE, TIMESTAMP '2026-11-02 10:00:00', TIMESTAMP '2026-11-02 10:00:00');
INSERT INTO members (login_id, nickname, email, password_hash, role, active, created_at, updated_at)
VALUES ('user2', '이영희', 'younghee@example.com', 'da8fbbd035ca784e2685a22f2a78321eeea5b9a2a5a99a453452bf02292653c2', 'USER', TRUE, TIMESTAMP '2026-11-03 11:00:00', TIMESTAMP '2026-11-03 11:00:00');

INSERT INTO posts (category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at)
VALUES (1, 1, '게시판 이용 안내', '게시판 이용 규칙을 꼭 읽어 주세요. 광고성 글은 숨김 처리됩니다.', 'P', 120, 3, TRUE, '안내,규칙', TIMESTAMP '2026-11-01 09:30:00', TIMESTAMP '2026-11-01 09:30:00');
INSERT INTO posts (category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at)
VALUES (2, 2, 'Spring Boot 3 마이그레이션 후기', 'javax 에서 jakarta 로 패키지가 바뀌어서 import 를 모두 고쳤습니다.', 'P', 45, 2, FALSE, 'spring,java', TIMESTAMP '2026-11-10 14:00:00', TIMESTAMP '2026-11-10 14:00:00');
INSERT INTO posts (category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at)
VALUES (3, 3, 'H2 콘솔 접속이 안 됩니다', 'spring.h2.console.enabled 를 켰는데도 404 가 나옵니다. 어떻게 해야 하나요?', 'P', 12, 0, FALSE, 'h2,spring', TIMESTAMP '2026-11-12 08:15:00', TIMESTAMP '2026-11-12 08:15:00');
INSERT INTO posts (category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at)
VALUES (2, 3, '점심 메뉴 추천 받습니다', '회사 근처 맛집 공유해 주세요.', 'P', 30, 1, FALSE, '잡담', TIMESTAMP '2026-11-20 11:50:00', TIMESTAMP '2026-11-20 11:50:00');

INSERT INTO comments (post_id, author_id, parent_id, content, deleted, created_at, updated_at)
VALUES (2, 3, NULL, '정리 감사합니다!', FALSE, TIMESTAMP '2026-11-10 15:00:00', TIMESTAMP '2026-11-10 15:00:00');
INSERT INTO comments (post_id, author_id, parent_id, content, deleted, created_at, updated_at)
VALUES (2, 2, 1, '도움이 되었다니 다행입니다.', FALSE, TIMESTAMP '2026-11-10 15:30:00', TIMESTAMP '2026-11-10 15:30:00');
INSERT INTO comments (post_id, author_id, parent_id, content, deleted, created_at, updated_at)
VALUES (3, 1, NULL, 'h2-console 경로와 인터셉터 설정을 확인해 보세요.', FALSE, TIMESTAMP '2026-11-12 09:00:00', TIMESTAMP '2026-11-12 09:00:00');

INSERT INTO post_likes (post_id, member_id) VALUES (2, 3);
INSERT INTO post_likes (post_id, member_id) VALUES (2, 1);
INSERT INTO post_likes (post_id, member_id) VALUES (4, 2);
