// 알림 큐와 발송 워커
#ifndef BOARD_NOTIFICATION_SERVICE_H
#define BOARD_NOTIFICATION_SERVICE_H

#include <condition_variable>
#include <cstddef>
#include <deque>
#include <list>
#include <memory>
#include <mutex>
#include <string>
#include <thread>

#include "board/domain.h"

namespace board {

class NotificationSender {
public:
    virtual ~NotificationSender() {}
    virtual bool send(const Notification& notification) = 0;
};

class NotificationService {
public:
    NotificationService();
    ~NotificationService();

    void enqueue(long memberId, NotificationType type, const std::string& message);
    void enqueue_format(long memberId, NotificationType type, const char* fmt, ...);
    std::size_t pending_count() const;
    std::size_t retry_count() const;
    std::size_t flush(NotificationSender& sender);

    void start_worker(NotificationSender& sender);
    void stop_worker();

    bool enable_wakeup_pipe();
    static std::string preview(const char* fmt, ...);

    // 구 알림 모듈 호환: 호출자가 release_detached 로 돌려줘야 하는 알림 객체
    static Notification* create_detached(long memberId, const std::string& message);
    static void release_detached(Notification* notification);

private:
    NotificationService(const NotificationService&);
    NotificationService& operator=(const NotificationService&);

    void run_worker(NotificationSender* sender);

    mutable std::mutex mutex_;
    std::condition_variable wakeup_;
    std::deque<Notification> queue_;
    // [BadCode][MEM-07] auto_ptr 를 담는 컨테이너(재시도 목록) 생성
    std::list<std::auto_ptr<Notification> > retry_;
    std::thread worker_;
    bool running_;
    int wakeRead_;
    int wakeWrite_;
};

}  // namespace board

#endif
