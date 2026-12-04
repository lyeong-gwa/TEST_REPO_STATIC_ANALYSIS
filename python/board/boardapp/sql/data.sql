INSERT INTO categories (code, name, sort_order, writable) VALUES ('NOTICE', '공지사항', 1, 1);
INSERT INTO categories (code, name, sort_order, writable) VALUES ('FREE', '자유게시판', 2, 1);
INSERT INTO categories (code, name, sort_order, writable) VALUES ('QNA', '질문과 답변', 3, 1);
INSERT INTO categories (code, name, sort_order, writable) VALUES ('ARCHIVE', '보관함', 9, 0);

-- 비밀번호: admin / admin1234!, user1 / user1234!, user2 / user1234!
INSERT INTO members (login_id, nickname, email, password_hash, role, active, created_at)
VALUES ('admin', '관리자', 'admin@example.com', 'pbkdf2$1000$a1b2c3d4$b2e0bbb53c599f7ba670e24e2ac5ab92c529909e40dc0382c266e059583c487e', 'ADMIN', 1, '2026-11-01 09:00:00');
INSERT INTO members (login_id, nickname, email, password_hash, role, active, created_at)
VALUES ('user1', '김철수', 'chulsoo@example.com', 'pbkdf2$1000$e5f6a7b8$25dd0e4bc2e18d2d26f7bddac1c65a9e20d5a1e6a719c34cd0019990fd754363', 'USER', 1, '2026-11-02 10:00:00');
INSERT INTO members (login_id, nickname, email, password_hash, role, active, created_at)
VALUES ('user2', '이영희', 'younghee@example.com', 'pbkdf2$1000$c9d0e1f2$ac5f814d0ab24728c23f4687f0e3b710206bd9e325cc285bc8d0369de543c389', 'USER', 1, '2026-11-03 11:00:00');

INSERT INTO posts (category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at)
VALUES (1, 1, '게시판 이용 안내', '게시판 이용 규칙을 꼭 읽어 주세요. 광고성 글은 숨김 처리됩니다.', 'P', 120, 0, 1, '안내,규칙', '2026-11-01 09:30:00', '2026-11-01 09:30:00');
INSERT INTO posts (category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at)
VALUES (2, 2, 'Flask 3 마이그레이션 후기', 'before_first_request 가 없어져서 앱 팩토리에서 초기화하도록 고쳤습니다.', 'P', 45, 2, 0, 'flask,python', '2026-11-10 14:00:00', '2026-11-10 14:00:00');
INSERT INTO posts (category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at)
VALUES (3, 3, 'sqlite 파일이 잠겨요', '테스트를 병렬로 돌리면 database is locked 오류가 납니다. 어떻게 해야 하나요?', 'P', 12, 0, 0, 'sqlite,python', '2026-11-12 08:15:00', '2026-11-12 08:15:00');
INSERT INTO posts (category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at)
VALUES (2, 3, '점심 메뉴 추천 받습니다', '회사 근처 맛집 공유해 주세요.', 'P', 30, 1, 0, '잡담', '2026-11-20 11:50:00', '2026-11-20 11:50:00');

INSERT INTO comments (post_id, author_id, parent_id, content, deleted, created_at)
VALUES (2, 3, NULL, '정리 감사합니다!', 0, '2026-11-10 15:00:00');
INSERT INTO comments (post_id, author_id, parent_id, content, deleted, created_at)
VALUES (2, 2, 1, '도움이 되었다니 다행입니다.', 0, '2026-11-10 15:30:00');
INSERT INTO comments (post_id, author_id, parent_id, content, deleted, created_at)
VALUES (3, 1, NULL, '테스트마다 다른 sqlite 파일을 쓰도록 바꿔 보세요.', 0, '2026-11-12 09:00:00');

INSERT INTO post_likes (post_id, member_id) VALUES (2, 3);
INSERT INTO post_likes (post_id, member_id) VALUES (2, 1);
INSERT INTO post_likes (post_id, member_id) VALUES (4, 2);
