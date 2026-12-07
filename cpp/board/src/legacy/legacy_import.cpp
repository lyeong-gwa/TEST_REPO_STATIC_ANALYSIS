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
    // [BadCode][TYP-07] bool 포인터 변수 자체에 false 대입 (가리키는 값은 그대로)
    include = false;
}

void print_import_summary(int rows, int skipped) {
    std::cout << "가져온 행 " << rows << " / 건너뜀 " << skipped << '\n';
    // [BadCode][API-10] 출력 스트림(cout)을 다시 출력 스트림에 보냄
    std::cout << "가져오기 완료" << std::cout;
}

}  // namespace legacy
}  // namespace board
