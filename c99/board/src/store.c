/* store.c - 메모리 저장소 생성/해제, 공용 증가 버퍼, 데모 데이터, 스냅샷 파일 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#include "../include/board/board.h"
#include "../include/board/category.h"
#include "../include/board/comment.h"
#include "../include/board/member.h"
#include "../include/board/post.h"
#include "../include/board/text.h"

#define STORE_INITIAL_CAP 8
#define SNAPSHOT_HEADER "# board-snapshot"

board_status board_store_init(struct board_store *store, const char *upload_dir)
{
    if (store == NULL || upload_dir == NULL) {
        return BOARD_ERR_INVALID;
    }
    memset(store, 0, sizeof(*store));
    store->next_id = 1;
    text_copy(store->upload_dir, sizeof(store->upload_dir), upload_dir);
    return category_seed_defaults(store);
}

void board_store_destroy(struct board_store *store)
{
    size_t i;
    if (store == NULL) {
        return;
    }
    for (i = 0; i < store->post_count; i++) {
        free(store->posts[i].content);
    }
    free(store->members);
    free(store->categories);
    free(store->posts);
    free(store->comments);
    free(store->attachments);
    free(store->likes);
    memset(store, 0, sizeof(*store));
}

/*
 * needed 개 이상을 담을 새 용량 (두 배씩 늘림). 호출하는 쪽이
 * realloc(items, new_cap * sizeof(*items)) 로 늘리고, 성공했을 때만 용량을 바꾼다.
 */
size_t board_grow_cap(size_t cap, size_t needed)
{
    size_t new_cap = cap;
    if (new_cap == 0) {
        new_cap = STORE_INITIAL_CAP;
    }
    while (new_cap < needed) {
        new_cap *= 2;
    }
    return new_cap;
}

long board_next_id(struct board_store *store)
{
    return store->next_id++;
}

const char *board_status_text(board_status status)
{
    const char *text = "알 수 없는 오류";
    switch (status) {
    case BOARD_OK:
        text = "성공";
        break;
    case BOARD_ERR_INVALID:
        text = "입력값 오류";
        break;
    case BOARD_ERR_NOT_FOUND:
        text = "대상을 찾을 수 없음";
        break;
    case BOARD_ERR_DUPLICATE:
        text = "중복";
        break;
    case BOARD_ERR_FORBIDDEN:
        text = "권한 없음";
        break;
    case BOARD_ERR_NO_MEMORY:
        text = "메모리 부족";
        break;
    case BOARD_ERR_IO:
        text = "파일 입출력 오류";
        break;
    default:
        break;
    }
    return text;
}

/* 개발/시연용 데이터: 회원 3명, 글 4개, 댓글 3개 */
board_status board_seed_demo(struct board_store *store)
{
    long admin = 0;
    long user1 = 0;
    long user2 = 0;
    long welcome = 0;
    long question = 0;
    long reply_to = 0;
    long ignored = 0;
    board_status st = member_join(store, "admin", "관리자", "admin@example.com", "admin1234", &admin);
    if (st == BOARD_OK) {
        st = member_join(store, "user1", "첫번째회원", "user1@example.com", "password1", &user1);
    }
    if (st == BOARD_OK) {
        st = member_join(store, "user2", "두번째회원", "user2@example.com", "password2", &user2);
    }
    if (st != BOARD_OK) {
        return st;
    }
    member_find(store, admin)->role = ROLE_ADMIN;
    st = post_create(store, admin, "notice", "게시판 이용 안내", "<b>환영합니다</b>. 공지를 꼭 읽어 주세요.", "공지,안내", &welcome);
    if (st == BOARD_OK) {
        st = post_create(store, user1, "free", "첫 글입니다", "C 로 만든 게시판 코어를 써 보고 있습니다.", "잡담", &ignored);
    }
    if (st == BOARD_OK) {
        st = post_create(store, user2, "qna", "첨부 파일 크기 제한이 있나요?", "PDF 를 올리려는데 크기 제한이 궁금합니다.", "질문,첨부", &question);
    }
    if (st == BOARD_OK) {
        st = post_create(store, user1, "free", "검색 기능 후기", "제목에 들어간 단어가 먼저 나와서 좋네요.", "검색,후기", &ignored);
    }
    if (st == BOARD_OK) {
        st = comment_add(store, NULL, question, admin, 0, "첨부는 1MB 까지 가능합니다.", &reply_to);
    }
    if (st == BOARD_OK) {
        st = comment_add(store, NULL, question, user2, reply_to, "답변 감사합니다!", &ignored);
    }
    if (st == BOARD_OK) {
        st = comment_add(store, NULL, welcome, user1, 0, "확인했습니다.", &ignored);
    }
    return st;
}

/* 스냅샷 파일 끝에 마지막 저장 시각을 남긴다 */
board_status board_snapshot_touch(const char *path, const char *label)
{
    board_status status = BOARD_OK;
    FILE *fp = fopen(path, "r");
    if (fp == NULL) {
        return BOARD_ERR_IO;
    }
    // [BadCode][API-13] 읽기 전용("r")으로 연 파일에 fprintf 로 기록
    fprintf(fp, "%s %s %ld\n", SNAPSHOT_HEADER, label, (long)time(NULL));
    if (fclose(fp) != 0) {
        status = BOARD_ERR_IO;
    }
    return status;
}

/* 스냅샷 파일 첫 줄(머리말)을 읽어 돌려준다 */
board_status board_snapshot_version(const char *path, char *out, size_t cap)
{
    char line[BOARD_LINE_MAX] = "";
    board_status status = BOARD_OK;
    FILE *fp = fopen(path, "w");
    if (fp == NULL) {
        return BOARD_ERR_IO;
    }
    // [BadCode][API-11] 쓰기 전용("w")으로 연 파일에서 fgets 로 읽기
    if (fgets(line, (int)sizeof(line), fp) == NULL) {
        status = BOARD_ERR_INVALID;
    } else {
        line[strcspn(line, "\n")] = '\0';
        text_copy(out, cap, line);
    }
    fclose(fp);
    return status;
}
