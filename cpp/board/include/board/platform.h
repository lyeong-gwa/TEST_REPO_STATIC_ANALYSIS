// 플랫폼 호환 매크로 (MSVC 시절 코드를 GCC 로 옮기면서 남은 부분)
// 이 헤더는 legacy 모듈(gnu++98)에서도 포함하므로 C++98 문법만 쓴다.
#ifndef BOARD_PLATFORM_H
#define BOARD_PLATFORM_H

#ifdef _WIN32
#define BOARD_PATH_SEP '\\'
#define BOARD_PATH_SEP_STR "\\"
// [GoodCode][PRE-02] '#else' 로 공백 없이 작성
#else
#define BOARD_PATH_SEP '/'
#define BOARD_PATH_SEP_STR "/"
// [GoodCode][PRE-02] '#endif' 로 공백 없이 작성
#endif

#ifdef _WIN32
// [GoodCode][PRE-03] defined 는 식별자만 받고, 버전 비교는 별도의 식으로 둔다
#if defined(_MSC_VER) && _MSC_VER >= 1900
#define BOARD_HAS_SNPRINTF 1
#endif
#else
#define BOARD_HAS_SNPRINTF 1
#endif

// MSVC 전용 지정자를 GCC 속성으로 옮긴다 (포팅 호환).
#if !defined(_MSC_VER)
#ifndef __declspec
#define __declspec(spec) __attribute__((spec))
#endif
#endif

#define BOARD_VERSION_MAJOR 1
#define BOARD_VERSION_MINOR 4

#endif
