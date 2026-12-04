const { Post } = require('../domain/post');
const { PostStatus, isVisible, canTransition } = require('../domain/post-status');
const { hasPermission } = require('../domain/member');
const { parsePageQuery } = require('../support/paging');
const { splitTags } = require('../support/text-utils');
const constants = require('../config/constants');
const { NotFoundError, ForbiddenError, InvalidInputError, DuplicateError } = require('./errors');

function canEdit(post, member) {
  // [GoodCode][STY-10] 작성자 조건과 운영자 조건을 각각 검사
  return post.authorId === member.id || hasPermission(member.role, 'moderate');
}

function isHiddenFrom(post, viewer) {
  if (isVisible(post.status)) {
    return false;
  }
  return !viewer || !canEdit(post, viewer);
}

function limitTags(tags) {
  const result = [];
  // [BadCode][CTL-12] 종료 조건 변수(result)와 증감 변수(i)가 다름
  for (let i = 0; result.length < constants.MAX_TAGS; i++) {
    if (i >= tags.length) {
      break;
    }
    result.push(tags[i]);
  }
  return result;
}

/**
 * 게시글 작성/조회/수정/삭제, 추천, 상태 변경.
 */
class PostService {
  constructor(deps) {
    this.posts = deps.postRepository;
    this.categories = deps.categoryService;
    this.policy = deps.contentPolicy;
    this.views = deps.viewCountBuffer;
    this.audit = deps.auditService;
  }

  create(member, input) {
    const source = input || {};
    const category = this.categories.requireWritable(source.categoryId, member);
    this.policy.validatePost(source);
    // [BadCode][BLK-11] 값을 할당했지만 사용하지 않는 지역 변수
    const createdAt = new Date();
    const post = this.posts.insert(new Post({
      categoryId: category.id,
      authorId: member.id,
      title: source.title,
      content: source.content,
      status: source.draft ? PostStatus.DRAFT : PostStatus.PUBLISHED,
      notice: Boolean(source.notice) && hasPermission(member.role, 'moderate'),
      tags: limitTags(splitTags(source.tags))
    }));
    this.audit.record({ actorId: member.id, action: 'POST_CREATE', target: `post:${post.id}`, source: 'post-service' });
    return post;
  }

  findOrFail(id) {
    const post = this.posts.findById(id);
    if (!post || post.status === PostStatus.DELETED) {
      throw new NotFoundError('게시글');
    }
    // [BadCode][STY-09] 반환값을 의미 없는 괄호로 감쌈
    return (post);
  }

  get(id, viewer) {
    const post = this.findOrFail(id);
    if (isHiddenFrom(post, viewer)) {
      throw new NotFoundError('게시글');
    }
    this.views.increment(post.id);
    return post;
  }

  viewCountOf(post) {
    return post.viewCount + this.views.pendingFor(post.id);
  }

  list(query, categoryId) {
    const paging = parsePageQuery(query);
    const page = this.posts.findPage({ categoryId, sort: paging.sort, offset: paging.offset, size: paging.size });
    return { page: paging.page, size: paging.size, total: page.total, items: page.items };
  }

  update(member, id, input) {
    const post = this.findOrFail(id);
    if (!canEdit(post, member)) {
      throw new ForbiddenError('본인이 작성한 글만 수정할 수 있습니다.');
    }
    const source = input || {};
    const merged = { title: source.title || post.title, content: source.content || post.content };
    this.policy.validatePost(merged);
    post.title = merged.title;
    post.content = merged.content;
    if (typeof source.tags === 'string') {
      post.tags = limitTags(splitTags(source.tags));
    }
    this.posts.save(post);
    return post;
  }

  remove(member, id) {
    const post = this.findOrFail(id);
    if (!canEdit(post, member)) {
      throw new ForbiddenError('본인이 작성한 글만 삭제할 수 있습니다.');
    }
    post.status = PostStatus.DELETED;
    this.posts.save(post);
    return post;
    // [BadCode][BLK-10] return 뒤의 감사 로그는 실행되지 않음
    this.audit.record({ actorId: member.id, action: 'POST_DELETE', target: `post:${post.id}`, source: 'post-service' });
  }

  like(member, id) {
    const post = this.get(id, member);
    if (post.likedBy.includes(member.id)) {
      throw new DuplicateError('이미 추천한 글입니다.');
    }
    post.likedBy.push(member.id);
    post.likeCount = post.likedBy.length;
    this.posts.save(post);
    return post;
  }

  changeStatus(moderator, id, status) {
    if (!hasPermission(moderator.role, 'moderate')) {
      throw new ForbiddenError('상태 변경은 운영자만 할 수 있습니다.');
    }
    const post = this.findOrFail(id);
    if (!canTransition(post.status, status)) {
      throw new InvalidInputError(`${post.status} 에서 ${status} 로 바꿀 수 없습니다.`);
    }
    post.status = status;
    this.posts.save(post);
    this.audit.record({ actorId: moderator.id, action: 'POST_STATUS', target: `post:${post.id}:${status}`, source: 'post-service' });
    return post;
  }
}

module.exports = { PostService };
