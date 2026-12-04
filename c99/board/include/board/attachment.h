/* attachment.h - 첨부 파일 (파일은 업로드 디렉터리, 메타데이터는 저장소) */
#ifndef BOARD_ATTACHMENT_H
#define BOARD_ATTACHMENT_H

#include <stddef.h>

#include "board/board.h"

#define ATTACHMENT_MAX_BYTES (1024L * 1024L)
#define ATTACHMENT_PREVIEW_MAX 4096

/* 미리보기용으로 읽어 들인 파일 앞부분 */
struct attachment_blob {
    size_t length;
    // [GoodCode][MEM-10] 배열 멤버의 크기를 명시
    unsigned char data[ATTACHMENT_PREVIEW_MAX];
};

const char *attachment_content_type(const char *file_name);
board_status attachment_store(struct board_store *store, long post_id, const char *original_name,
                              const unsigned char *data, size_t length, long *out_id);
struct attachment *attachment_find(const struct board_store *store, long id);
board_status attachment_build_path(const struct board_store *store, const struct attachment *attachment, char *out,
                                   size_t cap);
board_status attachment_preview(const struct board_store *store, long id, size_t max_bytes,
                                struct attachment_blob **out);
void attachment_blob_free(struct attachment_blob *blob);
board_status attachment_remove(struct board_store *store, long id, char *err, size_t err_cap);
long attachment_checksum(const struct board_store *store, long id);
const char *attachment_sniff_type(const struct board_store *store, long id);

#endif
