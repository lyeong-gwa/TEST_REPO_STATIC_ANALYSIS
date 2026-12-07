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
  // [GoodCode][BLK-11][BLK-17][BLK-19] 반복 변수로 회원별 메일 생성
  for (const member of members) {
    mails.push({ to: member.email, subject });
  }
  return mails;
}

function buildPushes(devices, message) {
  const pushes = [];
  // [GoodCode][BLK-11][BLK-17][BLK-19] 반복 변수로 기기별 푸시 생성
  for (const device of devices) {
    pushes.push({ token: device.token, message });
  }
  return pushes;
}

module.exports = { buildNotices, buildMails, buildPushes };
