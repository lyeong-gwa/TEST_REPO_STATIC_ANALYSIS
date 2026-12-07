// 재전송 큐: 알림, 감사 로그, 첨부 업로드를 실패 시 다시 시도한다.
// 큐는 대기 건수로만 표현하고, 건별 전송은 콜백이 맡는다.
#ifndef BOARD_RETRY_QUEUE_H
#define BOARD_RETRY_QUEUE_H

namespace board {
namespace retry_queue {

// 반환: 0 모두 처리, 1 시도 횟수 소진, 2 아무것도 처리하지 못함
int drain_queue(int& pending, int limit, bool (*deliver)(int));
int flush_audit(int& lines, int limit, bool (*write)(int));
int upload_pending(int& ids, int limit, bool (*upload)(int));

}  // namespace retry_queue
}  // namespace board

#endif
