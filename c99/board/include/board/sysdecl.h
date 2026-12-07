/* sysdecl.h - 빌드 없이 소스만 읽는 정적 분석기는 시스템 헤더를 찾지 못하므로, 쓰는 libc 함수의 선언을 한 번 더 둔다 (표준 헤더 선언과 호환) */
#ifndef BOARD_SYSDECL_H
#define BOARD_SYSDECL_H

#include <stddef.h>

#ifndef NULL
#define NULL ((void *)0)
#endif

void free(void *ptr);
char *strcpy(char *dest, const char *src);
int snprintf(char *str, size_t size, const char *format, ...);

#endif
