// 게시판 권한 비트와 권한 집합
#ifndef BOARD_ACCESS_FLAGS_H
#define BOARD_ACCESS_FLAGS_H

namespace board {
namespace access {

enum AccessBit { ACCESS_READ = 0x01, ACCESS_WRITE = 0x02, ACCESS_DELETE = 0x04, ACCESS_PIN = 0x08 };

bool can_delete(int perm, bool isOwner);
bool can_pin(int perm, bool isAdmin);
bool is_hidden(int flags);

class AccessSet {
public:
    explicit AccessSet(int mask) : mask_(mask) {}

    // [BadCode][OOP-59] 값 반환형의 const 는 효과가 없다 (함수 const 를 의도한 것으로 보임)
    const int mask() { return mask_; }
    bool allows(int bit) const { return (mask_ & bit) != 0; }

private:
    int mask_;
};

}  // namespace access
}  // namespace board

#endif
