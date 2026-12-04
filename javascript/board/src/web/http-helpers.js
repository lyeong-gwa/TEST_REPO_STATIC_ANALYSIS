// 요청 파라미터 파싱과 응답 DTO 변환
const { statusLabel } = require('../domain/post-status');
const { InvalidInputError } = require('../service/errors');

function parseId(raw) {
  const id = Number.parseInt(raw, 10);
  // [GoodCode][TYP-05] NaN 은 Number.isNaN() 으로 검사
  if (Number.isNaN(id) || id <= 0) {
    throw new InvalidInputError(`잘못된 식별자입니다: ${raw}`);
  }
  return id;
}

function optionalValue(value) {
  // [BadCode][STY-11] 지역 변수명으로 undefined 사용
  var undefined = void 0;
  return value === null ? undefined : value;
}

function toMemberResponse(member) {
  return {
    id: member.id,
    loginId: member.loginId,
    nickname: member.nickname,
    role: member.role,
    active: member.active,
    createdAt: member.createdAt.toISOString()
  };
}

function toPostSummary(post) {
  return {
    id: post.id,
    categoryId: post.categoryId,
    authorId: post.authorId,
    title: post.title,
    status: statusLabel(post.status),
    visibility: post.visibility,
    notice: post.notice,
    viewCount: post.viewCount,
    likeCount: post.likeCount,
    tags: post.tags.slice(),
    createdAt: post.createdAt.toISOString()
  };
}

function toPostDetail(post, viewCount) {
  return Object.assign(toPostSummary(post), {
    content: post.content,
    viewCount,
    updatedAt: post.updatedAt.toISOString()
  });
}

function toCommentResponse(comment) {
  return {
    id: comment.id,
    postId: comment.postId,
    parentId: optionalValue(comment.parentId),
    authorId: comment.authorId,
    content: comment.content,
    deleted: comment.deleted,
    createdAt: comment.createdAt.toISOString()
  };
}

function toCommentThread(thread) {
  return Object.assign(toCommentResponse(thread.comment), {
    replies: thread.replies.map(reply => toCommentResponse(reply))
  });
}

function toAttachmentResponse(attachment) {
  return {
    id: attachment.id,
    postId: attachment.postId,
    originalName: attachment.originalName,
    sizeBytes: attachment.sizeBytes,
    contentType: attachment.contentType,
    downloadUrl: `/api/attachments/${attachment.id}`
  };
}

function toPage(page, mapper) {
  return {
    page: page.page,
    size: page.size,
    total: page.total,
    items: page.items.map(item => mapper(item))
  };
}

module.exports = {
  parseId,
  toMemberResponse,
  toPostSummary,
  toPostDetail,
  toCommentResponse,
  toCommentThread,
  toAttachmentResponse,
  toPage
};
