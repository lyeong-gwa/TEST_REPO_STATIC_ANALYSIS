// 구 관리도구 가져오기 연동. gnu++98 모듈이 포함하므로 C++98 문법만 쓴다.
#ifndef BOARD_LEGACY_IMPORT_H
#define BOARD_LEGACY_IMPORT_H

namespace board {
namespace legacy {

// 가져오기 옵션 플래그를 끈다.
void reset_include_flag(bool* include);

// 가져오기 결과를 콘솔 형식으로 출력한다.
void print_import_summary(int rows, int skipped);

}  // namespace legacy
}  // namespace board

#endif
