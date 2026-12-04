/* text.h - 문자열 유틸리티 (복사, 공백 제거, 태그 제거, CSV, 요약, 금칙어) */
#ifndef BOARD_TEXT_H
#define BOARD_TEXT_H

#include <stddef.h>

#include "board/board.h"

#define TEXT_FORBIDDEN_WORD_COUNT 4
// [BadCode][MEM-10] 크기를 지정하지 않은 배열 선언 (금칙어 표)
extern const char *const text_forbidden_words[];

size_t text_copy(char *dst, size_t cap, const char *src);
char *text_dup(const char *src);
char *text_trim(char *s);
void text_lower(char *dst, size_t cap, const char *src);
const char *text_find_ci(const char *haystack, const char *needle);
int text_contains_ci(const char *haystack, const char *needle);
size_t text_strip_tags(char *dst, size_t cap, const char *src);
size_t text_csv_escape(char *dst, size_t cap, const char *src);
int text_count_links(const char *s);
const char *text_find_forbidden(const char *s);
size_t text_char_count(const char *s);
void text_summary(char *dst, size_t cap, const char *src, size_t max_chars);
void text_format(const char *fmt, char (*out)[BOARD_LINE_MAX], ...);

#endif
