const { Comment, NotificationType } = require('../domain/entities');
const { hasPermission } = require('../domain/member');
const { isBlank, truncate } = require('../support/text-utils');
const constants = require('../config/constants');
const { InvalidInputError, ForbiddenError, NotFoundError } = require('./errors');

/**
 * 댓글 목록을 (원댓글, 답글 목록) 묶음으로 만든다. 답글은 한 단계만 허용한다.
 */
function buildThreads(comments) {
  const roots = [];
  const repliesByParent = new Map();
  for (const comment of comments) {
    if (comment.parentId) {
      const siblings = repliesByParent.get(comment.parentId) || [];
      siblings.push(comment);
      repliesByParent.set(comment.parentId, siblings);
    } else {
      roots.push(comment);
    }
  }
  return roots.map(root => ({ comment: root, replies: repliesByParent.get(root.id) || [] }));
}

class CommentService {
  constructor(deps) {
    this.comments = deps.commentRepository;
    this.posts = deps.postService;
    this.notifications = deps.notificationService;
  }

  add(member, postId, input) {
    const post = this.posts.get(postId, member);
    const source = input || {};
    const content = typeof source.content === 'string' ? source.content.trim() : '';
    if (isBlank(content) || content.length > constants.COMMENT_MAX_LENGTH) {
      throw new InvalidInputError(`댓글은 1~${constants.COMMENT_MAX_LENGTH}자로 입력하세요.`);
    }
    const parentId = source.parentId ? Number(source.parentId) : null;
    // [GoodCode][CTL-16] 라벨 붙은 블록 대신 검증 메서드로 분리
    this.validateParent(post, parentId);
    const comment = this.comments.insert(new Comment({ postId: post.id, authorId: member.id, parentId, content }));
    this.notifyAuthor(post, comment, member);
    return comment;
  }

  validateParent(post, parentId) {
    if (!parentId) {
      return;
    }
    const parent = this.comments.findById(parentId);
    if (!parent || parent.postId !== post.id) {
      throw new InvalidInputError('부모 댓글이 이 글에 없습니다.');
    }
    if (parent.parentId) {
      throw new InvalidInputError('답글에는 다시 답글을 달 수 없습니다.');
    }
  }

  notifyAuthor(post, comment, member) {
    if (post.authorId === member.id) {
      return null;
    }
    const type = comment.parentId ? NotificationType.REPLY : NotificationType.COMMENT;
    return this.notifications.notify(post.authorId, type, { nickname: member.nickname, title: truncate(post.title, 30) });
  }

  listForPost(postId) {
    const post = this.posts.findOrFail(postId);
    return buildThreads(this.comments.findByPost(post.id));
  }

  remove(member, commentId) {
    const comment = this.comments.findById(commentId);
    if (!comment) {
      throw new NotFoundError('댓글');
    }
    if (comment.authorId !== member.id && !hasPermission(member.role, 'moderate')) {
      throw new ForbiddenError('본인이 작성한 댓글만 삭제할 수 있습니다.');
    }
    // [GoodCode][BLK-09] 이미 삭제된 댓글이면 그대로 반환 (빈 블록 없음)
    if (comment.deleted) {
      return comment;
    }
    comment.deleted = true;
    comment.content = '삭제된 댓글입니다.';
    this.comments.save(comment);
    return comment;
  }
}

module.exports = { CommentService, buildThreads };
