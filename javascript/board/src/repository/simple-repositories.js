const { TableRepository } = require('./memory-table');

class CategoryRepository extends TableRepository {
  constructor() {
    super('categories');
  }

  findByCode(code) {
    const found = this.findAll(category => category.code === code);
    return found.length > 0 ? found[0] : null;
  }
}

class CommentRepository extends TableRepository {
  constructor() {
    super('comments');
  }

  findByPost(postId) {
    return this.findAll(comment => comment.postId === postId).sort((a, b) => a.id - b.id);
  }
}

class AttachmentRepository extends TableRepository {
  constructor() {
    super('attachments');
  }

  findByPost(postId) {
    return this.findAll(attachment => attachment.postId === postId);
  }
}

class AuditRepository extends TableRepository {
  constructor() {
    super('audit_events');
  }
}

class NotificationRepository extends TableRepository {
  constructor() {
    super('notifications');
  }

  findByMember(memberId) {
    return this.findAll(notification => notification.memberId === memberId);
  }
}

module.exports = {
  CategoryRepository,
  CommentRepository,
  AttachmentRepository,
  AuditRepository,
  NotificationRepository
};
