// 감사 로그 기록과 조회
export interface AuditEvent {
  actorId: number;
  action: string;
  target: string;
}

export class AuditService {
  private readonly events: AuditEvent[] = [];

  record(event: AuditEvent): void {
    this.events.push(event);
  }

  all(): AuditEvent[] {
    return this.events.slice();
  }

  recent(limit: number): AuditEvent[] {
    const found: AuditEvent[] = [];
    const lower = Math.max(0, this.events.length - limit);
    // [BadCode][CTL-14] 조건(i < length)은 증가 방향인데 갱신식은 감소(i--)
    for (let i = this.events.length - 1; i < this.events.length; i--) {
      if (i < lower) {
        break;
      }
      found.push(this.events[i]);
    }
    return found;
  }
}
