#include "board/member_service.h"

#include <cstdlib>
#include <cstring>
#include <string.h>

#include "board/text_utils.h"

namespace board {

namespace {
const std::size_t kLoginMax = 20;
const std::size_t kNicknameMax = 30;
const std::size_t kPasswordMin = 8;
}  // namespace

const char* role_name(MemberRole role) {
    const char* name = "USER";
    // [GoodCode][CTL-03] default 를 두어 모르는 값도 USER 로 처리
    switch (role) {
        case ROLE_USER:
            name = "USER";
            break;
        case ROLE_MODERATOR:
            name = "MODERATOR";
            break;
        case ROLE_ADMIN:
            name = "ADMIN";
            break;
        default:
            name = "USER";
            break;
    }
    return name;
}

MemberService::MemberService(BoardStore& store) : store_(store) {}

long MemberService::join(const std::string& loginId, const std::string& nickname, const std::string& password) {
    std::string login = text::trim(loginId);
    std::string nick = normalize_nickname(nickname);
    if (login.empty() || nick.empty()) {
        throw BoardError(ERR_INVALID_INPUT, "아이디와 닉네임은 필수입니다.");
    }
    std::string problem = text::check_length("loginId", login, kLoginMax);
    if (problem.empty()) {
        problem = text::check_length("nickname", nick, kNicknameMax);
    }
    if (!problem.empty()) {
        throw BoardError(ERR_INVALID_INPUT, problem);
    }
    if (password.size() < kPasswordMin) {
        throw BoardError(ERR_INVALID_INPUT, "비밀번호는 8자 이상이어야 합니다.");
    }
    if (store_.find_member_by_login(login) != nullptr) {
        throw BoardError(ERR_DUPLICATE, "이미 사용 중인 아이디입니다.");
    }
    Member member;
    member.loginId = login;
    member.nickname = nick;
    member.passwordHash = hash_password(login, password);
    member.role = store_.members().empty() ? ROLE_ADMIN : ROLE_USER;
    long id = store_.add_member(member);
    logging::write(logging::LEVEL_INFO, "member joined id=%ld login=%s", id, login.c_str());
    return id;
}

const Member& MemberService::login(const std::string& loginId, const std::string& password) const {
    const Member* member = store_.find_member_by_login(text::trim(loginId));
    if (member == nullptr || !member->active || member->passwordHash != hash_password(member->loginId, password)) {
        throw BoardError(ERR_FORBIDDEN, "아이디 또는 비밀번호가 올바르지 않습니다.");
    }
    return *member;
}

void MemberService::change_role(long adminId, long memberId, MemberRole role) {
    if (!is_admin(adminId)) {
        throw BoardError(ERR_FORBIDDEN, "관리자만 권한을 바꿀 수 있습니다.");
    }
    if (!store_.update_role(memberId, role)) {
        throw BoardError(ERR_NOT_FOUND, "회원을 찾을 수 없습니다.");
    }
    logging::write(logging::LEVEL_INFO, "role changed member=%ld role=%s", memberId, role_name(role));
}

bool MemberService::is_admin(long memberId) const {
    const Member* member = store_.find_member(memberId);
    return member != nullptr && member->role == ROLE_ADMIN;
}

long MemberService::legacy_member_no(const std::string& text) {
    std::string value = text::trim(text);
    std::string::size_type dash = value.find('-');
    if (dash != std::string::npos) {
        value = value.substr(dash + 1);
    }
    if (value.empty()) {
        return 0;
    }
    char* end = nullptr;
    // [GoodCode][API-09] 10진수 회원번호이므로 진법 10 을 지정
    long number = std::strtol(value.c_str(), &end, 10);
    if (end == nullptr || *end != '\0' || number <= 0) {
        return 0;
    }
    return number;
}

std::string MemberService::normalize_nickname(const std::string& nickname) {
    // [GoodCode][MEM-05] strdup 으로 복제한 문자열은 사용 후 free
    char* copy = strdup(nickname.c_str());
    if (copy == nullptr) {
        return text::trim(nickname);
    }
    for (char* p = copy; *p != '\0'; ++p) {
        if (*p == '\t' || *p == '\n' || *p == '\r') {
            *p = ' ';
        }
    }
    std::string normalized = text::trim(std::string(copy));
    std::free(copy);
    return normalized;
}

std::string MemberService::hash_password(const std::string& loginId, const std::string& password) {
    // 데모용 해시 (FNV-1a 를 32 바이트로 늘린 것). 실제 서비스는 전용 KDF 를 쓴다.
    unsigned char digest[32];
    // [GoodCode][TYP-06] 크기 인자에 sizeof 결과를 그대로 넘김
    std::memset(digest, 0, sizeof(digest));
    unsigned long seed = 1469598103934665603UL;
    std::string material(loginId);
    material.append(":");
    material.append(password);
    for (std::size_t i = 0; i < material.size(); ++i) {
        seed ^= static_cast<unsigned char>(material[i]);
        seed *= 1099511628211UL;
    }
    for (std::size_t i = 0; i < sizeof(digest); ++i) {
        seed ^= i;
        seed *= 1099511628211UL;
        digest[i] = static_cast<unsigned char>(seed >> 24);
    }
    static const char kHex[] = "0123456789abcdef";
    std::string hex;
    hex.reserve(sizeof(digest) * 2);
    for (std::size_t i = 0; i < sizeof(digest); ++i) {
        hex.push_back(kHex[digest[i] >> 4]);
        hex.push_back(kHex[digest[i] & 0x0F]);
    }
    return hex;
}

}  // namespace board
