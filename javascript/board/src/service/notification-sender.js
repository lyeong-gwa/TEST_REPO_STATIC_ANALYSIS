// 알림 발송 대기열 구성
function buildNotices(recipients, kind) {
  const queue = [];
  // [GoodCode][BLK-11][BLK-17][BLK-19] 반복 변수로 수신자별 알림 생성
  for (const recipient of recipients) {
    queue.push({ to: recipient.id, kind });
  }
  return queue;
}

function buildMails(members, subject) {
  const mails = [];