/* attachment.c - 첨부 저장(확장자 허용 목록, 크기 제한, 저장 이름), 미리보기, 삭제, 점검 */
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#include "../include/board/attachment.h"
#include "../include/board/post.h"
#include "../include/board/text.h"

#define ATTACHMENT_TYPE_COUNT 7
#define ATTACHMENT_PATH_CAP (BOARD_PATH_MAX + BOARD_FILE_NAME_MAX + 2)

struct extension_type {
    const char *extension;
    const char *content_type;
};

static const struct extension_type ATTACHMENT_TYPES[ATTACHMENT_TYPE_COUNT] = {
    { "jpg", "image/jpeg" },
    { "jpeg", "image/jpeg" },
    { "png", "image/png" },
    { "gif", "image/gif" },
    { "pdf", "application/pdf" },
    { "txt", "text/plain" },
    { "zip", "application/zip" }
};

static const char *extension_of(const char *file_name)
{
    const char *dot = strrchr(file_name, '.');
    if (dot == NULL || dot == file_name || dot[1] == '\0') {
        return NULL;
    }
    return dot + 1;
}

const char *attachment_content_type(const char *file_name)
{
    char lowered[16] = "";
    const char *extension = extension_of(file_name);
    size_t i;
    if (extension == NULL || strlen(extension) >= sizeof(lowered)) {
        return NULL;
    }
    text_lower(lowered, sizeof(lowered), extension);
    for (i = 0; i < ATTACHMENT_TYPE_COUNT; i++) {
        if (strcmp(ATTACHMENT_TYPES[i].extension, lowered) == 0) {
            return ATTACHMENT_TYPES[i].content_type;
        }
    }
    return NULL;
}

/* 경로 구분자와 ".." 가 들어간 이름은 받지 않는다 */
static int safe_name(const char *name)
{
    size_t len = strlen(name);
    return len > 0 && len <= BOARD_FILE_NAME_MAX && strpbrk(name, "/\\") == NULL && strstr(name, "..") == NULL;
}

board_status attachment_build_path(const struct board_store *store, const struct attachment *attachment, char *out,
                                   size_t cap)
{
    int written = snprintf(out, cap, "%s/%s", store->upload_dir, attachment->stored_name);
    board_status status = BOARD_OK;
    if (written < 0 || (size_t)written >= cap) {
        status = BOARD_ERR_INVALID;
    }
    return status;
}

static board_status write_file(const char *path, const unsigned char *data, size_t length)
{
    board_status status = BOARD_OK;
    FILE *fp = fopen(path, "wb");
    if (fp == NULL) {
        return BOARD_ERR_IO;
    }
    if (length > 0 && fwrite(data, sizeof(*data), length, fp) != length) {
        status = BOARD_ERR_IO;
    }
    if (fclose(fp) != 0) {
        status = BOARD_ERR_IO;
    }
    return status;
}

board_status attachment_store(struct board_store *store, long post_id, const char *original_name,
                              const unsigned char *data, size_t length, long *out_id)
{
    char path[ATTACHMENT_PATH_CAP] = "";
    struct attachment created = { 0 };
    struct attachment *grown = NULL;
    size_t new_cap;
    const char *content_type;
    const struct post *post = post_find(store, post_id);
    board_status status;
    if (post == NULL || post->status == POST_DELETED) {
        return BOARD_ERR_NOT_FOUND;
    }
    if (original_name == NULL || !safe_name(original_name)) {
        return BOARD_ERR_INVALID;
    }
    content_type = attachment_content_type(original_name);
    if (content_type == NULL || length > (size_t)ATTACHMENT_MAX_BYTES) {
        return BOARD_ERR_INVALID;
    }
    created.id = board_next_id(store);
    created.post_id = post_id;
    text_copy(created.original_name, sizeof(created.original_name), original_name);
    snprintf(created.stored_name, sizeof(created.stored_name), "%ld_%ld.%s", post_id, created.id,
             extension_of(original_name));
    text_lower(created.stored_name, sizeof(created.stored_name), created.stored_name);
    created.size_bytes = (long)length;
    text_copy(created.content_type, sizeof(created.content_type), content_type);
    created.created_at = time(NULL);
    status = attachment_build_path(store, &created, path, sizeof(path));
    if (status == BOARD_OK) {
        status = write_file(path, data, length);
    }
    if (status != BOARD_OK) {
        return status;
    }
    new_cap = board_grow_cap(store->attachment_cap, store->attachment_count + 1);
    grown = realloc(store->attachments, new_cap * sizeof(*store->attachments));
    if (grown == NULL) {
        remove(path);
        return BOARD_ERR_NO_MEMORY;
    }
    store->attachments = grown;
    store->attachment_cap = new_cap;
    store->attachments[store->attachment_count++] = created;
    if (out_id != NULL) {
        *out_id = created.id;
    }
    return BOARD_OK;
}

struct attachment *attachment_find(const struct board_store *store, long id)
{
    size_t i;
    for (i = 0; i < store->attachment_count; i++) {
        if (store->attachments[i].id == id) {
            return store->attachments + i;
        }
    }
    return NULL;
}

/* 파일 앞부분 max_bytes(최대 4KB)를 읽는다. 결과는 attachment_blob_free 로 해제 */
board_status attachment_preview(const struct board_store *store, long id, size_t max_bytes,
                                struct attachment_blob **out)
{
    char path[ATTACHMENT_PATH_CAP] = "";
    const struct attachment *attachment = attachment_find(store, id);
    struct attachment_blob *blob = NULL;
    size_t want = max_bytes;
    FILE *fp;
    if (attachment == NULL) {
        return BOARD_ERR_NOT_FOUND;
    }
    if (attachment_build_path(store, attachment, path, sizeof(path)) != BOARD_OK) {
        return BOARD_ERR_INVALID;
    }
    if (want > ATTACHMENT_PREVIEW_MAX) {
        want = ATTACHMENT_PREVIEW_MAX;
    }
    blob = malloc(sizeof(*blob) + want * sizeof(blob->data[0]));
    if (blob == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    fp = fopen(path, "rb");
    if (fp == NULL) {
        free(blob);
        return BOARD_ERR_IO;
    }
    blob->length = fread(blob->data, sizeof(blob->data[0]), want, fp);
    fclose(fp);
    *out = blob;
    return BOARD_OK;
}

void attachment_blob_free(struct attachment_blob *blob)
{
    free(blob);
}

static void attachment_errorf(char *err, size_t cap, const char *fmt, ...)
{
    va_list args;
    va_start(args, fmt);
    if (err == NULL || cap == 0) {
        va_end(args);
        return;
    }
    // [BadCode][VAR-03] va_start 를 한 번 더 호출
    va_start(args, fmt);
    vsnprintf(err, cap, fmt, args);
    va_end(args);
}

board_status attachment_remove(struct board_store *store, long id, char *err, size_t err_cap)
{
    char path[ATTACHMENT_PATH_CAP] = "";
    struct attachment *attachment = attachment_find(store, id);
    size_t index;
    if (attachment == NULL) {
        attachment_errorf(err, err_cap, "attachment %ld not found", id);
        return BOARD_ERR_NOT_FOUND;
    }
    text_copy(path, sizeof(path), store->upload_dir);
    // [BadCode][API-08] sprintf 의 대상 버퍼(path)를 소스 인자로도 사용
    sprintf(path, "%s/%s", path, attachment->stored_name);
    if (remove(path) != 0) {
        attachment_errorf(err, err_cap, "cannot remove %s", path);
        return BOARD_ERR_IO;
    }
    index = (size_t)(attachment - store->attachments);
    memmove(&store->attachments[index], &store->attachments[index + 1],
            (store->attachment_count - index - 1) * sizeof(*store->attachments));
    store->attachment_count--;
    return BOARD_OK;
}

/* 내용 검사용 간단한 체크섬. 실패하면 -1 */
long attachment_checksum(const struct board_store *store, long id)
{
    char path[ATTACHMENT_PATH_CAP] = "";
    const struct attachment *attachment = attachment_find(store, id);
    long sum = 0;
    int ch;
    FILE *fp;
    if (attachment == NULL || attachment_build_path(store, attachment, path, sizeof(path)) != BOARD_OK) {
        return -1;
    }
    fp = fopen(path, "w");
    if (fp == NULL) {
        return -1;
    }
    // [BadCode][API-11] 쓰기 전용("w")으로 연 파일에서 fgetc 로 읽기
    while ((ch = fgetc(fp)) != EOF) {
        sum = (sum * 31 + ch) % 1000000007L;
    }
    fclose(fp);
    return sum;
}

/* 확장자가 아니라 파일 앞부분(매직 넘버)으로 형식을 추정한다 */
const char *attachment_sniff_type(const struct board_store *store, long id)
{
    static const unsigned char PNG_MAGIC[4] = { 0x89, 'P', 'N', 'G' };
    static const unsigned char PDF_MAGIC[4] = { '%', 'P', 'D', 'F' };
    unsigned char head[8] = { 0 };
    char path[ATTACHMENT_PATH_CAP] = "";
    const struct attachment *attachment = attachment_find(store, id);
    const char *type = "application/octet-stream";
    size_t got;
    FILE *fp;
    if (attachment == NULL || attachment_build_path(store, attachment, path, sizeof(path)) != BOARD_OK) {
        return NULL;
    }
    fp = fopen(path, "rb");
    if (fp == NULL) {
        return NULL;
    }
    got = fread(head, sizeof(head[0]), sizeof(head), fp);
    fclose(fp);
    if (got < sizeof(PNG_MAGIC)) {
        return type;
    }
    // [BadCode][TYP-06] memcmp 의 길이 인자에 비교식(bool)을 넘김
    if (memcmp(head, PNG_MAGIC, sizeof(PNG_MAGIC) != 0) == 0) {
        type = "image/png";
    } else if (memcmp(head, PDF_MAGIC, sizeof(PDF_MAGIC)) == 0) {
        type = "application/pdf";
    }
    return type;
}
