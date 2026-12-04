// 게시판 도메인 모델
// legacy 모듈(gnu++98)에서도 포함하므로 C++98 문법만 쓴다.
#ifndef BOARD_DOMAIN_H
#define BOARD_DOMAIN_H

#include <stdexcept>
#include <string>
#include <vector>

namespace board {

enum MemberRole { ROLE_USER = 0, ROLE_MODERATOR = 1, ROLE_ADMIN = 2 };

enum PostStatus { POST_DRAFT = 0, POST_PUBLISHED = 1, POST_HIDDEN = 2, POST_DELETED = 3 };

enum NotificationType { NOTIFY_COMMENT = 0, NOTIFY_MENTION = 1, NOTIFY_NOTICE = 2 };

struct Member {
    long id;
    std::string loginId;
    std::string nickname;
    std::string passwordHash;
    MemberRole role;
    bool active;

    Member() : id(0), role(ROLE_USER), active(true) {}
};

struct Category {
    long id;
    std::string name;
    int sortOrder;

    Category() : id(0), sortOrder(0) {}
};

struct Post {
    long id;
    long categoryId;
    long authorId;
    std::string title;
    std::string body;
    PostStatus status;
    long viewCount;
    std::string createdAt;

    Post() : id(0), categoryId(0), authorId(0), status(POST_DRAFT), viewCount(0) {}
};

struct Comment {
    long id;
    long postId;
    long authorId;
    std::string body;
    std::string createdAt;

    Comment() : id(0), postId(0), authorId(0) {}
};

struct Attachment {
    long id;
    long postId;
    std::string originalName;
    std::string storedName;
    long size;

    Attachment() : id(0), postId(0), size(0) {}
};

// 알림 한 건. 생성자로만 만든다.
class Notification {
public:
    Notification(long memberId, NotificationType type, const std::string& message);

    long memberId() const { return memberId_; }
    NotificationType type() const { return type_; }
    const std::string& message() const { return message_; }
    bool delivered() const { return delivered_; }
    void markDelivered() { delivered_ = true; }

private:
    long memberId_;
    NotificationType type_;
    std::string message_;
    bool delivered_;
};

struct AuditEvent {
    std::string at;
    long actorId;
    std::string action;
    std::string target;

    AuditEvent() : actorId(0) {}
};

// 목록 조회용 페이지 요청 (값 타입)
struct PageRequest {
    int page;
    int size;
};

// 일별 집계 한 줄 (값 타입)
struct DailyCount {
    char day[11];
    int posts;
    int comments;
};

enum ErrorCode {
    ERR_INVALID_INPUT = 1,
    ERR_NOT_FOUND = 2,
    ERR_DUPLICATE = 3,
    ERR_FORBIDDEN = 4,
    ERR_STORAGE = 5
};

// 서비스 계층 오류. 메시지는 사용자에게 그대로 보여 줄 수 있는 문장이다.
class BoardError : public std::runtime_error {
public:
    BoardError(ErrorCode code, const std::string& message) : std::runtime_error(message), code_(code) {}

    ErrorCode code() const { return code_; }

private:
    ErrorCode code_;
};

}  // namespace board

#endif
