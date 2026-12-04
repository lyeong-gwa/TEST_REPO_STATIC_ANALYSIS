const { AuditEvent } = require('../domain/entities');

function createEvent(entry) {
  // [GoodCode][API-04] 호출 위치는 arguments.callee.caller 대신 호출자가 source 로 명시
  const source = entry.source || 'app';
  return new AuditEvent({
    actorId: entry.actorId || null,
    action: entry.action,
    target: entry.target || null,
    clientIp: entry.clientIp || null,
    source
  });
}

/**
 * 로그인, 권한 변경, 글 삭제 같은 주요 행위를 감사 로그로 남긴다.
 */
class AuditService {
  constructor(auditRepository) {
    this.events = auditRepository;
  }

  record(entry) {
    return this.events.insert(createEvent(entry));
  }

  recent(limit) {
    const events = this.events.findAll();
    const result = [];
    const lower = Math.max(0, events.length - limit);
    // [BadCode][CTL-14] 조건(i < length)과 반대 방향(i--)으로 증감
    for (let i = events.length - 1; i < events.length; i--) {
      if (i < lower) {
        break;
      }
      result.push(events[i]);
    }
    return result;
  }

  findByActor(actorId) {
    return this.events.findAll(event => event.actorId === actorId);
  }
}

module.exports = { AuditService };
