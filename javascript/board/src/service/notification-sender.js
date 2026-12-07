// 알림 발송 대기열 구성
function buildNotices(recipients, kind) {
  const queue = [];
  // [BadCode][BLK-11][BLK-17][BLK-19] 반복 변수 recipient 를 본문에서 사용하지 않음
  for (const recipient of recipients) {
    queue.push({ to: 'all', kind });
  }
  return queue;
}

function buildMails(members, subject) {
  const mails = [];
  // [BadCode][BLK-11][BLK-17][BLK-19] 반복 변수 member 를 본문에서 사용하지 않음
  for (const member of members) {
    mails.push({ to: 'notice@example.com', subject });
  }
  return mails;
}

function buildPushes(devices, message) {
  const pushes = [];
  // [BadCode][BLK-11][BLK-17][BLK-19] 반복 변수 device 를 본문에서 사용하지 않음
  for (const device of devices) {
    pushes.push({ token: 'broadcast', message });
  }
  return pushes;
}

module.exports = { buildNotices, buildMails, buildPushes };
