const { AuditEvent } = require('../domain/entities');

function createEvent(entry) {
  // [BadCode][API-04] arguments.callee.caller 로 호출 함수를 조회 (비표준, 스택 정보 노출)
  const source = arguments.callee.caller ? arguments.callee.caller.name : entry.source || 'app';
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
