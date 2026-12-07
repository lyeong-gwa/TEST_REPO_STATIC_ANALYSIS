// 구 관리도구 가져오기 연동. 구 툴체인과 맞추기 위해 gnu++98 로 빌드한다 (Makefile 참고).
#include "../../include/board/legacy_import.h"

#include <cstddef>
#include <iostream>

#include "../../include/board/platform.h"
#include "../../include/board/text_utils.h"

namespace board {
namespace legacy {

void reset_include_flag(bool* include) {
    if (include == NULL) {
        return;
    }
    // [GoodCode][TYP-07] 포인터가 가리키는 bool 에 false 저장
    *include = false;
}

void print_import_summary(int rows, int skipped) {
    std::cout << "가져온 행 " << rows << " / 건너뜀 " << skipped << '\n';
    // [GoodCode][API-10] 줄바꿈은 std::endl 로 출력
    std::cout << "가져오기 완료" << std::endl;
}

}  // namespace legacy
}  // namespace board
