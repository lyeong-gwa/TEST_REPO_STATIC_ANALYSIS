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
    // [GoodCode][CTL-14] 감소 방향 조건(i >= 0)으로 통일
    for (let i = this.events.length - 1; i >= 0; i--) {
      if (i < lower) {
        break;
      }
      found.push(this.events[i]);
    }
    return found;
  }
}
