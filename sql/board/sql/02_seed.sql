-- 기본 데이터 (개발/검증용)
-- 날짜는 실행 시점 기준 상대값으로 넣는다. 야간 배치의 "30일 지난 알림", "1년 미접속" 조건이 언제 실행해도 같은 결과를 내도록 하기 위함.

-- [GoodCode][SQL-05] 컬럼 목록을 명시한 카테고리 INSERT
INSERT INTO categories (code, name, sort_order, writable)
VALUES ('NOTICE', '공지사항', 1, TRUE),
       ('FREE', '자유게시판', 2, TRUE),
       ('QNA', '질문과 답변', 3, TRUE),
       ('ARCHIVE', '보관함', 9, FALSE);

-- 비밀번호: admin / admin1234!, 나머지 / user1234!
INSERT INTO members (login_id, nickname, email, password_hash, role, active, failed_login_count, last_login_at, created_at, updated_at)
VALUES ('admin', '관리자', 'admin@example.com', '7ea7ff28b10ad6b735bb4fb5b3144b174c2bd449cdddc9cc6b5666734da4cc41', 'ADMIN', TRUE, 0, now() - INTERVAL '1 day', now() - INTERVAL '400 days', now() - INTERVAL '400 days'),
       ('user1', '김철수', 'chulsoo@example.com', 'da8fbbd035ca784e2685a22f2a78321eeea5b9a2a5a99a453452bf02292653c2', 'USER', TRUE, 0, now() - INTERVAL '2 days', now() - INTERVAL '300 days', now() - INTERVAL '300 days'),
       ('user2', '이영희', 'younghee@example.com', 'da8fbbd035ca784e2685a22f2a78321eeea5b9a2a5a99a453452bf02292653c2', 'USER', TRUE, 3, now() - INTERVAL '3 days', now() - INTERVAL '200 days', now() - INTERVAL '200 days'),
       ('user3', '박민수', 'minsu@example.com', 'da8fbbd035ca784e2685a22f2a78321eeea5b9a2a5a99a453452bf02292653c2', 'USER', TRUE, 1, now() - INTERVAL '400 days', now() - INTERVAL '500 days', now() - INTERVAL '500 days'),
       ('user4', '최지우', 'jiwoo@example.com', 'da8fbbd035ca784e2685a22f2a78321eeea5b9a2a5a99a453452bf02292653c2', 'USER', FALSE, 0, now() - INTERVAL '90 days', now() - INTERVAL '120 days', now() - INTERVAL '30 days');

INSERT INTO posts (category_id, author_id, title, content, status, view_count, like_count, notice, tags, created_at, updated_at)
VALUES (1, 1, '게시판 이용 안내', '게시판 이용 규칙을 꼭 읽어 주세요. 광고성 글은 신고 3건이면 숨김 처리됩니다.', 'P', 120, 0, TRUE, '안내,규칙', now() - INTERVAL '60 days', now() - INTERVAL '60 days'),
       (2, 2, 'Spring Boot 3 마이그레이션 후기', 'javax 에서 jakarta 로 패키지가 바뀌어서 import 를 모두 고쳤습니다.', 'P', 45, 2, FALSE, 'spring,java', now() - INTERVAL '45 days', now() - INTERVAL '45 days'),
       (3, 3, 'H2 콘솔 접속이 안 됩니다', 'spring.h2.console.enabled 를 켰는데도 404 가 나옵니다.', 'P', 12, 0, FALSE, 'h2,spring', now() - INTERVAL '40 days', now() - INTERVAL '40 days'),
       (2, 3, '점심 메뉴 추천 받습니다', '회사 근처 맛집 공유해 주세요.', 'P', 30, 1, FALSE, '잡담', now() - INTERVAL '10 days', now() - INTERVAL '10 days'),
       (3, 2, 'PostgreSQL 복합 인덱스 순서 질문', '(category_id, created_at) 와 (created_at, category_id) 중 어느 쪽이 좋을까요?', 'P', 8, 2, FALSE, 'postgresql,index', now() - INTERVAL '5 days', now() - INTERVAL '5 days'),
       (2, 4, '중고 노트북 팝니다', '연락 주세요.', 'H', 3, 0, FALSE, '거래', now() - INTERVAL '15 days', now() - INTERVAL '14 days'),
       (2, 5, '무료 쿠폰 받아가세요', '아래 링크에서 바로 받으세요.', 'P', 50, 0, FALSE, '광고', now() - INTERVAL '3 days', now() - INTERVAL '3 days'),
       (4, 1, '지난 공지 모음', '보관용 글입니다.', 'D', 200, 0, FALSE, NULL, now() - INTERVAL '80 days', now() - INTERVAL '70 days');

INSERT INTO comments (post_id, author_id, parent_id, body, deleted, written_at)
VALUES (2, 3, NULL, '정리 감사합니다!', FALSE, now() - INTERVAL '44 days'),
       (2, 2, 1, '도움이 되었다니 다행입니다.', FALSE, now() - INTERVAL '43 days'),
       (3, 1, NULL, 'h2-console 경로와 인터셉터 설정을 확인해 보세요.', FALSE, now() - INTERVAL '39 days'),
       (3, 3, 3, '해결했습니다. 감사합니다.', FALSE, now() - INTERVAL '38 days'),
       (4, 2, NULL, '회사 앞 국밥집 추천합니다.', FALSE, now() - INTERVAL '9 days'),
       (5, 1, NULL, 'EXPLAIN ANALYZE 결과를 같이 올려 주세요.', FALSE, now() - INTERVAL '4 days'),
       (7, 2, NULL, '광고 글 신고했습니다.', FALSE, now() - INTERVAL '2 days'),
       (4, 4, NULL, '작성자가 삭제한 댓글입니다.', TRUE, now() - INTERVAL '8 days');

INSERT INTO attachments (post_id, original_name, stored_name, size_bytes, content_type, uploaded_at)
VALUES (2, 'migration-guide.pdf', '2c9a6e1f-guide.pdf', 482133, 'application/pdf', now() - INTERVAL '45 days'),
       (3, 'h2-error.png', '7b31d0aa-error.png', 90211, 'image/png', now() - INTERVAL '40 days'),
       (5, 'explain.txt', 'e04f9c12-explain.txt', 2048, 'text/plain', now() - INTERVAL '5 days');

INSERT INTO post_likes (post_id, member_id, liked_at)
VALUES (2, 3, now() - INTERVAL '44 days'),
       (2, 1, now() - INTERVAL '42 days'),
       (4, 2, now() - INTERVAL '9 days'),
       (5, 1, now() - INTERVAL '4 days'),
       (5, 3, now() - INTERVAL '4 days');

INSERT INTO post_reports (post_id, reporter_id, reason, reported_at)
VALUES (7, 2, '광고', now() - INTERVAL '2 days'),
       (7, 3, '광고', now() - INTERVAL '2 days'),
       (7, 4, '스팸 링크', now() - INTERVAL '1 day'),
       (4, 5, '게시판 성격과 맞지 않음', now() - INTERVAL '8 days');

INSERT INTO notifications (member_id, post_id, kind, message, read_at, created_at)
VALUES (2, 2, 'COMMENT', '내 글에 새 댓글이 달렸습니다.', now() - INTERVAL '43 days', now() - INTERVAL '44 days'),
       (3, 3, 'COMMENT', '내 글에 새 댓글이 달렸습니다.', now() - INTERVAL '38 days', now() - INTERVAL '39 days'),
       (3, 4, 'COMMENT', '내 글에 새 댓글이 달렸습니다.', NULL, now() - INTERVAL '9 days'),
       (2, 5, 'COMMENT', '내 글에 새 댓글이 달렸습니다.', now() - INTERVAL '3 days', now() - INTERVAL '4 days'),
       (4, 6, 'POST_HIDDEN', '신고 누적으로 글이 숨김 처리되었습니다.', NULL, now() - INTERVAL '14 days'),
       (2, NULL, 'NOTICE', '서비스 점검 안내: 이번 주 일요일 02:00~04:00', NULL, now() - INTERVAL '35 days');

INSERT INTO audit_events (actor_id, action, target, client_ip, occurred_at)
VALUES (1, 'LOGIN', 'member:1', '10.0.0.15', now() - INTERVAL '1 day'),
       (1, 'POST_HIDE', 'post:6', '10.0.0.15', now() - INTERVAL '14 days'),
       (2, 'LOGIN', 'member:2', '10.0.0.27', now() - INTERVAL '2 days');

INSERT INTO search_logs (member_id, keyword, searched_at)
VALUES (2, 'spring', now() - INTERVAL '20 days'),
       (3, 'spring', now() - INTERVAL '12 days'),
       (NULL, 'spring', now() - INTERVAL '2 days'),
       (2, 'postgresql', now() - INTERVAL '6 days'),
       (1, 'postgresql', now() - INTERVAL '4 days'),
       (3, 'h2', now() - INTERVAL '41 days'),
       (3, '맛집', now() - INTERVAL '10 days');

-- 지난번 집계 결과 (통계 배치가 다시 계산한다)
INSERT INTO search_keyword_stats (keyword, hit_count, last_searched_at)
VALUES ('spring', 2, now() - INTERVAL '12 days');
