// 댓글, 게시판, 첨부 파일, 감사 이벤트, 알림

class Comment {
  constructor(props) {
    const source = props || {};
    this.id = source.id || null;
    this.postId = source.postId;
    this.authorId = source.authorId;
    this.parentId = source.parentId || null;
    this.content = source.content;
    this.deleted = false;
    this.createdAt = source.createdAt || new Date();
  }
}

class Category {
  constructor(props) {
    const source = props || {};
    this.id = source.id || null;
    this.code = source.code;
    this.name = source.name;
    this.sortOrder = source.sortOrder || 0;
    this.writable = source.writable !== false;
  }
}

class Attachment {
  constructor(props) {
    const source = props || {};
    this.id = source.id || null;
    this.postId = source.postId;
    this.originalName = source.originalName;
    this.storedName = source.storedName;
    this.sizeBytes = source.sizeBytes;
    this.contentType = source.contentType;
    this.createdAt = source.createdAt || new Date();
  }
}

class AuditEvent {
  constructor(props) {
    const source = props || {};
    this.id = source.id || null;
    this.actorId = source.actorId;
    this.action = source.action;
    this.target = source.target;
    this.clientIp = source.clientIp;
    this.source = source.source;
    this.occurredAt = source.occurredAt || new Date();
  }
}

const NotificationType = Object.freeze({
  COMMENT: 'COMMENT',
  REPLY: 'REPLY',
  LIKE: 'LIKE',
  NOTICE: 'NOTICE'
});

class Notification {
  constructor(props) {
    const source = props || {};
    this.id = source.id || null;
    this.memberId = source.memberId;
    this.type = source.type;
    this.channel = source.channel;
    this.message = source.message;
    this.read = false;
    this.createdAt = source.createdAt || new Date();
  }
}

module.exports = { Comment, Category, Attachment, AuditEvent, NotificationType, Notification };
