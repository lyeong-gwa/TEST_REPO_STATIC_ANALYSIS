// 회원 가입, 로그인, 권한 관리
#ifndef BOARD_MEMBER_SERVICE_H
#define BOARD_MEMBER_SERVICE_H

#include <string>

#include "board/board_store.h"
#include "board/domain.h"

namespace board {

const char* role_name(MemberRole role);

class MemberService {
public:
    explicit MemberService(BoardStore& store);

    long join(const std::string& loginId, const std::string& nickname, const std::string& password);
    const Member& login(const std::string& loginId, const std::string& password) const;
    void change_role(long adminId, long memberId, MemberRole role);
    bool is_admin(long memberId) const;

    // 구 회원 DB 의 회원번호 문자열(예: "M-000123")을 숫자로 바꾼다. 실패하면 0.
    static long legacy_member_no(const std::string& text);
    static std::string normalize_nickname(const std::string& nickname);
    static std::string hash_password(const std::string& loginId, const std::string& password);

private:
    BoardStore& store_;
};

}  // namespace board

#endif
