/* text.c - 문자열 유틸리티. 한글(UTF-8)은 바이트 단위로 건드리지 않고 그대로 둔다. */
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "board/text.h"

#define TEXT_ELLIPSIS "..."

const char *const text_forbidden_words[TEXT_FORBIDDEN_WORD_COUNT] = {
    "casino",
    "도박",
    "대출광고",
    "free-money"
};

static char ascii_lower(char c)
{
    char lowered = c;
    if (c >= 'A' && c <= 'Z') {
        lowered = (char)(c - 'A' + 'a');
    }
    return lowered;
}

static int is_space(char c)
{
    return c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == '\v';
}

size_t text_copy(char *dst, size_t cap, const char *src)
{
    size_t len = 0;
    if (cap == 0) {
        return 0;
    }
    if (src != NULL) {
        while (src[len] != '\0' && len + 1 < cap) {
            dst[len] = src[len];
            len++;
        }
    }
    dst[len] = '\0';
    return len;
}

char *text_dup(const char *src)
{
    size_t len = strlen(src);
    char *copy = malloc((len + 1) * sizeof(char));
    if (copy != NULL) {
        memcpy(copy, src, (len + 1) * sizeof(char));
    }
    return copy;
}

char *text_trim(char *s)
{
    char *end;
    while (is_space(*s)) {
        s++;
    }
    end = s + strlen(s);
    while (end > s && is_space(end[-1])) {
        end--;
    }
    *end = '\0';
    return s;
}

/* dst 와 src 가 같은 버퍼여도 된다 */
void text_lower(char *dst, size_t cap, const char *src)
{
    size_t i = 0;
    if (cap == 0) {
        return;
    }
    while (src[i] != '\0' && i + 1 < cap) {
        dst[i] = ascii_lower(src[i]);
        i++;
    }
    dst[i] = '\0';
}

const char *text_find_ci(const char *haystack, const char *needle)
{
    size_t nlen = strlen(needle);
    const char *p;
    if (nlen == 0) {
        return haystack;
    }
    for (p = haystack; *p != '\0'; p++) {
        size_t i = 0;
        while (i < nlen && p[i] != '\0' && ascii_lower(p[i]) == ascii_lower(needle[i])) {
            i++;
        }
        if (i == nlen) {
            return p;
        }
    }
    return NULL;
}

int text_contains_ci(const char *haystack, const char *needle)
{
    return haystack != NULL && text_find_ci(haystack, needle) != NULL;
}

size_t text_strip_tags(char *dst, size_t cap, const char *src)
{
    size_t len = 0;
    int in_tag = 0;
    const char *p;
    if (cap == 0) {
        return 0;
    }
    for (p = src; *p != '\0' && len + 1 < cap; p++) {
        if (*p == '<') {
            in_tag = 1;
        } else if (*p == '>' && in_tag) {
            in_tag = 0;
        } else if (!in_tag) {
            dst[len++] = *p;
        }
    }
    dst[len] = '\0';
    return len;
}

/* 쉼표, 큰따옴표, 줄바꿈이 있으면 큰따옴표로 감싸고 안의 큰따옴표는 두 번 쓴다 */
size_t text_csv_escape(char *dst, size_t cap, const char *src)
{
    size_t len = 0;
    int quote = strpbrk(src, ",\"\n") != NULL;
    const char *p;
    if (cap < 3) {
        if (cap > 0) {
            dst[0] = '\0';
        }
        return 0;
    }
    if (quote) {
        dst[len++] = '"';
    }
    for (p = src; *p != '\0' && len + 3 < cap; p++) {
        if (*p == '"') {
            dst[len++] = '"';
        }
        dst[len++] = *p;
    }
    if (quote) {
        dst[len++] = '"';
    }
    dst[len] = '\0';
    return len;
}

int text_count_links(const char *s)
{
    int count = 0;
    const char *p = s;
    while ((p = text_find_ci(p, "http")) != NULL) {
        if (strncmp(p + 4, "://", 3) == 0 || strncmp(p + 4, "s://", 4) == 0) {
            count++;
        }
        p += 4;
    }
    return count;
}

const char *text_find_forbidden(const char *s)
{
    size_t i;
    for (i = 0; i < TEXT_FORBIDDEN_WORD_COUNT; i++) {
        if (text_contains_ci(s, text_forbidden_words[i])) {
            return text_forbidden_words[i];
        }
    }
    return NULL;
}

/* UTF-8 글자 수 (이어지는 바이트 10xxxxxx 는 세지 않는다) */
size_t text_char_count(const char *s)
{
    size_t count = 0;
    const unsigned char *p;
    for (p = (const unsigned char *)s; *p != '\0'; p++) {
        if ((*p & 0xC0u) != 0x80u) {
            count++;
        }
    }
    return count;
}

/* 앞에서 max_chars 글자만 남기고, 잘렸으면 "..." 을 붙인다 */
void text_summary(char *dst, size_t cap, const char *src, size_t max_chars)
{
    size_t limit = max_chars;
    size_t chars = 0;
    size_t bytes = 0;
    const unsigned char *p = (const unsigned char *)src;
#ifdef BOARD_TEXT_LEGACY
    // [GoodCode][PRE-03] defined 는 이름에만 쓰고 비교는 따로 한다
#if defined(BOARD_LINE_MAX) && BOARD_LINE_MAX > 120
    limit = 120;
#endif
#endif
    if (cap < sizeof(TEXT_ELLIPSIS)) {
        text_copy(dst, cap, src);
        return;
    }
    while (p[bytes] != '\0') {
        if ((p[bytes] & 0xC0u) != 0x80u) {
            if (chars == limit) {
                break;
            }
            chars++;
        }
        bytes++;
    }
    if (p[bytes] == '\0') {
        text_copy(dst, cap, src);
        return;
    }
    if (bytes + sizeof(TEXT_ELLIPSIS) > cap) {
        bytes = cap - sizeof(TEXT_ELLIPSIS);
        while (bytes > 0 && (p[bytes] & 0xC0u) == 0x80u) {
            bytes--;
        }
    }
    memcpy(dst, src, bytes);
    memcpy(dst + bytes, TEXT_ELLIPSIS, sizeof(TEXT_ELLIPSIS));
}

void text_format(const char *fmt, char (*out)[BOARD_LINE_MAX], ...)
{
    va_list args;
    // [BadCode][VAR-04] 배열 포인터 파라미터(out)를 va_start 의 기준 인자로 사용
    va_start(args, out);
    vsnprintf(*out, BOARD_LINE_MAX, fmt, args);
    va_end(args);
}
