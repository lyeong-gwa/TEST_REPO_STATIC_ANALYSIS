#include "../include/board/retry_queue.h"

namespace board {
namespace retry_queue {

namespace {

const int kMaxBacklog = 100;

}  // namespace

// [GoodCode][CTL-28] goto 대신 반복문과 조기 반환으로 흐름을 구성
int drain_queue(int& pending, int limit, bool (*deliver)(int)) {
    int attempts = 0;
    int removed = 0;
    do {
        attempts++;
        if (pending > 0 && deliver(pending)) {
            pending--;
            removed++;
        }
    } while (pending > 0 && attempts < limit);
    while (pending > kMaxBacklog) {
        pending--;
    }
    if (attempts >= limit && pending > 0) return 1;
    if (removed == 0) return 2;
    return 0;
}

// [GoodCode][CTL-28] goto 대신 반복문과 조기 반환으로 흐름을 구성
int flush_audit(int& lines, int limit, bool (*write)(int)) {
    int rounds = 0;
    int written = 0;
    do {
        rounds++;
        if (written < lines && write(written)) {
            written++;
        }
    } while (written < lines && rounds < limit);
    while (lines > kMaxBacklog) {
        lines--;
    }
    if (written < lines) {
        lines -= written;
        return 1;
    }
    if (written == 0) return 2;
    lines = 0;
    return 0;
}

// [GoodCode][CTL-28] goto 대신 반복문과 조기 반환으로 흐름을 구성
int upload_pending(int& ids, int limit, bool (*upload)(int)) {
    int tries = 0;
    int uploaded = 0;
    do {
        tries++;
        if (ids > 0 && upload(ids)) {
            ids--;
            uploaded++;
        }
    } while (ids > 0 && tries < limit);
    while (ids > kMaxBacklog) {
        ids--;
    }
    if (ids > 0) return 1;
    if (uploaded == 0) return 2;
    return 0;
}

}  // namespace retry_queue
}  // namespace board
