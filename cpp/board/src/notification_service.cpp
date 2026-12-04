#include "board/notification_service.h"

#include <unistd.h>

#include <cstdarg>
#include <cstdio>
#include <cstdlib>

#include "board/text_utils.h"

namespace board {

namespace {
const std::size_t kPreviewMax = 120;
}  // namespace

Notification::Notification(long memberId, NotificationType type, const std::string& message)
    : memberId_(memberId), type_(type), message_(message), delivered_(false) {}

NotificationService::NotificationService() : running_(false), wakeRead_(-1), wakeWrite_(-1) {}

NotificationService::~NotificationService() {
    stop_worker();
    if (wakeRead_ >= 0) {
        ::close(wakeRead_);
    }
    if (wakeWrite_ >= 0) {
        ::close(wakeWrite_);
    }
}

void NotificationService::enqueue(long memberId, NotificationType type, const std::string& message) {
    {
        std::lock_guard<std::mutex> guard(mutex_);
        queue_.push_back(Notification(memberId, type, message));
    }
    wakeup_.notify_one();
    if (wakeWrite_ >= 0) {
        char signal = 'n';
        ssize_t written = ::write(wakeWrite_, &signal, 1);
        (void)written;
    }
}

void NotificationService::enqueue_format(long memberId, NotificationType type, const char* fmt, ...) {
    char message[256] = {0};
    va_list args;
    va_start(args, fmt);
    // [BadCode][VAR-03] 같은 va_list 에 va_start 를 두 번 호출
    va_start(args, fmt);
    std::vsnprintf(message, sizeof(message), fmt, args);
    va_end(args);
    enqueue(memberId, type, std::string(message));
}

std::size_t NotificationService::pending_count() const {
    // [BadCode][OOP-17] 이름 없는 임시 lock_guard - 문장이 끝나면 바로 잠금이 풀린다
    std::lock_guard<std::mutex>{mutex_};
    return queue_.size();
}

std::size_t NotificationService::retry_count() const {
    std::lock_guard<std::mutex> guard(mutex_);
    return retry_.size();
}

std::size_t NotificationService::flush(NotificationSender& sender) {
    std::deque<Notification> batch;
    {
        std::lock_guard<std::mutex> guard(mutex_);
        batch.swap(queue_);
    }
    std::size_t delivered = 0;
    for (std::size_t i = 0; i < batch.size(); ++i) {
        if (sender.send(batch[i])) {
            batch[i].markDelivered();
            ++delivered;
            continue;
        }
        logging::write(logging::LEVEL_WARN, "notification failed member=%ld", batch[i].memberId());
        std::lock_guard<std::mutex> guard(mutex_);
        retry_.emplace_back(new Notification(batch[i]));
    }
    return delivered;
}

void NotificationService::start_worker(NotificationSender& sender) {
    std::lock_guard<std::mutex> guard(mutex_);
    if (running_) {
        return;
    }
    running_ = true;
    worker_ = std::thread(&NotificationService::run_worker, this, &sender);
}

void NotificationService::stop_worker() {
    {
        std::lock_guard<std::mutex> guard(mutex_);
        if (!running_) {
            return;
        }
        running_ = false;
    }
    wakeup_.notify_all();
    if (worker_.joinable()) {
        worker_.join();
    }
}

void NotificationService::run_worker(NotificationSender* sender) {
    std::unique_lock<std::mutex> lock(mutex_);
    while (running_ || !queue_.empty()) {
        if (queue_.empty()) {
            wakeup_.wait(lock);
            continue;
        }
        Notification next = queue_.front();
        queue_.pop_front();
        lock.unlock();
        bool sent = sender->send(next);
        lock.lock();
        if (!sent) {
            retry_.emplace_back(new Notification(next));
        }
    }
}

bool NotificationService::enable_wakeup_pipe() {
    if (wakeRead_ >= 0) {
        return true;
    }
    // [BadCode][API-07] pipe 에 원소 1개짜리 배열을 넘김 (pipefd[2] 필요)
    int fds[1];
    if (::pipe(fds) != 0) {
        return false;
    }
    wakeRead_ = fds[0];
    wakeWrite_ = fds[1];
    return true;
}

std::string NotificationService::preview(const char* fmt, ...) {
    char text[kPreviewMax + 1] = {0};
    va_list args;
    // [BadCode][VAR-01] va_start 한 va_list 를 va_end 없이 함수 종료
    va_start(args, fmt);
    std::vsnprintf(text, sizeof(text), fmt, args);
    return text::abbreviate(std::string(text), kPreviewMax);
}

Notification* NotificationService::create_detached(long memberId, const std::string& message) {
    // [BadCode][MEM-04] 생성자가 있는 클래스(Notification)를 malloc 으로 할당
    Notification* slot = static_cast<Notification*>(std::malloc(sizeof(Notification)));
    if (slot == nullptr) {
        return nullptr;
    }
    *slot = Notification(memberId, NOTIFY_NOTICE, message);
    return slot;
}

void NotificationService::release_detached(Notification* notification) {
    std::free(notification);
}

}  // namespace board
