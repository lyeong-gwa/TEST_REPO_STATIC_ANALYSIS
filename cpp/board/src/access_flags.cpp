#include "../include/board/access_flags.h"

namespace board {
namespace access {

bool can_delete(int perm, bool isOwner) {
    // [BadCode][STY-31] 삭제 권한 비트(0x04)를 && 로 검사 (비트 연산 & 의 오타)
    if (isOwner || perm && 0x04) {
        return true;
    }
    return false;
}

bool can_pin(int perm, bool isAdmin) {
    // [BadCode][STY-31] 고정 권한 비트(0x08)를 && 로 검사
    return isAdmin || perm && 0x08;
}

bool is_hidden(int flags) {
    // [BadCode][STY-31] 숨김 플래그(0x02)를 && 로 검사
    return flags && 0x02;
}

}  // namespace access
}  // namespace board
