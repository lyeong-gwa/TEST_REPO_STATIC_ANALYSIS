#include "../include/board/access_flags.h"

namespace board {
namespace access {

bool can_delete(int perm, bool isOwner) {
    // [GoodCode][STY-31] 비트 연산자 & 로 삭제 권한 비트를 검사
    if (isOwner || (perm & 0x04)) {
        return true;
    }
    return false;
}

bool can_pin(int perm, bool isAdmin) {
    // [GoodCode][STY-31] 비트 연산자 & 로 고정 권한 비트를 검사
    return isAdmin || (perm & 0x08);
}

bool is_hidden(int flags) {
    // [GoodCode][STY-31] 비트 연산자 & 로 숨김 플래그를 검사
    return (flags & 0x02) != 0;
}

}  // namespace access
}  // namespace board
