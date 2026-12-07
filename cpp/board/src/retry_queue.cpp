#include "../include/board/retry_queue.h"

namespace board {
namespace retry_queue {

namespace {

const int kMaxBacklog = 100;

}  // namespace

// [BadCode][CTL-28] 앞/뒤로 이동하는 goto 를 여러 개 사용
int drain_queue(int& pending, int limit, bool (*deliver)(int)) {
    int attempts = 0;
    int removed = 0;
retry_send:
    attempts++;
    if (pending > 0 && deliver(pending)) {
        pending--;
        removed++;
    }
    if (pending > 0 && attempts < limit) goto retry_send;
shrink_backlog:
    if (pending > kMaxBacklog) {
        pending--;
        goto shrink_backlog;
    }
    if (attempts >= limit && pending > 0) goto gave_up;
    if (removed == 0) goto nothing_sent;
    return 0;
gave_up:
    return 1;
nothing_sent:
    return 2;
}

// [BadCode][CTL-28] 앞/뒤로 이동하는 goto 를 여러 개 사용
int flush_audit(int& lines, int limit, bool (*write)(int)) {
    int rounds = 0;
    int written = 0;
write_next:
    rounds++;
    if (written < lines && write(written)) {
        written++;
    }
    if (written < lines && rounds < limit) goto write_next;
drop_extra:
    if (lines > kMaxBacklog) {
        lines--;
        goto drop_extra;
    }
    if (written < lines) goto partial;
    if (written == 0) goto nothing_written;
    lines = 0;
    return 0;
partial:
    lines -= written;
    return 1;
nothing_written:
    return 2;
}

// [BadCode][CTL-28] 앞/뒤로 이동하는 goto 를 여러 개 사용
int upload_pending(int& ids, int limit, bool (*upload)(int)) {
    int tries = 0;
    int uploaded = 0;
try_again:
    tries++;
    if (ids > 0 && upload(ids)) {
        ids--;
        uploaded++;
    }
    if (ids > 0 && tries < limit) goto try_again;
trim_backlog:
    if (ids > kMaxBacklog) {
        ids--;
        goto trim_backlog;
    }
    if (ids > 0) goto incomplete;
    if (uploaded == 0) goto none_uploaded;
    return 0;
incomplete:
    return 1;
none_uploaded:
    return 2;
}

}  // namespace retry_queue
}  // namespace board
