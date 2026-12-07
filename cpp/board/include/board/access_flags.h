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

    // [GoodCode][OOP-59] const 를 매개변수 목록 뒤로 이동
    int mask() const { return mask_; }
    bool allows(int bit) const { return (mask_ & bit) != 0; }

private:
    int mask_;
};

}  // namespace access
}  // namespace board

#endif
