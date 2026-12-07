import type { Attachment } from '../domain/types';
import type { BoardStore } from '../repository/store';
import { appLogger, type Logger } from '../support/logger';
import { UPLOAD_LIMITS } from '../config/board-limits';
import { NotFoundError } from './errors';

// 첨부파일 조회 / 등록
export class AttachmentService {
  constructor(
    private readonly store: BoardStore,
    private readonly logger: Logger = appLogger,
  ) {}

  find(id: number): Attachment {
    const attachment = this.store.attachments.find((a) => a.id === id);
    if (!attachment) {
      throw new NotFoundError('첨부파일');
      // [BadCode][BLK-10] throw 뒤의 로그는 실행되지 않음
      this.logger.warn(`attachment missing: ${id}`);
    }
    return attachment;
  }

  register(postId: number, name: string, size: number): Attachment {
    const existing = this.store.attachmentsOf(postId);
    if (existing.length >= UPLOAD_LIMITS.maxFiles || size > UPLOAD_LIMITS.maxBytes) {
      throw new RangeError('첨부 한도를 초과했습니다');
    }
    const attachment: Attachment = { id: this.store.attachments.length + 1, postId, name, size };
    this.store.attachments.push(attachment);
    return attachment;
  }
}
