const fs = require('node:fs');
const path = require('node:path');
const { Attachment } = require('../domain/entities');
const { extensionOf, isAllowedExtension, sanitizeName, storedNameFor } = require('../support/file-names');
const constants = require('../config/constants');
const logger = require('../support/logger');
const { InvalidInputError, NotFoundError, ForbiddenError, StorageError } = require('./errors');

/**
 * 첨부 파일 저장소. 파일은 dataDir/attachments 아래에 임의 이름으로 저장한다.
 */
class AttachmentService {
  constructor(deps) {
    this.attachments = deps.attachmentRepository;
    this.posts = deps.postService;
    this.directory = path.join(deps.dataDir, 'attachments');
  }

  store(member, postId, upload) {
    const post = this.posts.findOrFail(postId);
    if (post.authorId !== member.id) {
      throw new ForbiddenError('본인이 작성한 글에만 파일을 첨부할 수 있습니다.');
    }
    const source = upload || {};
    const originalName = sanitizeName(source.fileName);
    if (!isAllowedExtension(originalName)) {
      throw new InvalidInputError(`허용되지 않는 확장자입니다: ${extensionOf(originalName)}`);
    }
    const buffer = Buffer.from(String(source.dataBase64 || ''), 'base64');
    if (buffer.length === 0 || buffer.length > constants.ATTACHMENT_MAX_BYTES) {
      throw new InvalidInputError('첨부 파일 크기가 올바르지 않습니다.');
    }
    const storedName = storedNameFor(originalName);
    // [GoodCode][API-01] console.log 대신 로거로 기록
    logger.debug('storing attachment', { postId: post.id, storedName, size: buffer.length });
    try {
      fs.mkdirSync(this.directory, { recursive: true });
      fs.writeFileSync(path.join(this.directory, storedName), buffer);
    } catch (error) {
      throw new StorageError(`첨부 파일 저장에 실패했습니다: ${error.message}`);
    }
    return this.attachments.insert(new Attachment({
      postId: post.id,
      originalName,
      storedName,
      sizeBytes: buffer.length,
      contentType: source.contentType || 'application/octet-stream'
    }));
  }

  open(id) {
    const attachment = this.attachments.findById(id);
    if (!attachment) {
      throw new NotFoundError('첨부 파일');
    }
    const filePath = path.join(this.directory, attachment.storedName);
    if (!fs.existsSync(filePath)) {
      // [GoodCode][BLK-10] 경고 로그를 throw 앞에서 기록
      logger.warn('attachment file missing', { id: attachment.id, filePath });
      throw new NotFoundError('첨부 파일');
    }
    return { attachment, filePath };
  }

  listForPost(postId) {
    const post = this.posts.findOrFail(postId);
    return this.attachments.findByPost(post.id);
  }

  remove(member, id) {
    const attachment = this.attachments.findById(id);
    if (!attachment) {
      throw new NotFoundError('첨부 파일');
    }
    const post = this.posts.findOrFail(attachment.postId);
    if (post.authorId !== member.id) {
      throw new ForbiddenError('본인이 작성한 글의 첨부 파일만 삭제할 수 있습니다.');
    }
    this.attachments.remove(attachment.id);
    const filePath = path.join(this.directory, attachment.storedName);
    try {
      fs.unlinkSync(filePath);
      // [GoodCode][BLK-09] 파일 삭제 실패를 로그로 남김
    } catch (error) {
      logger.warn('attachment file delete failed', { filePath, reason: error.message });
    }
    return attachment;
  }
}

module.exports = { AttachmentService };
