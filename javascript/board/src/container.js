// 저장소와 서비스를 조립한다 (Java 버전의 스프링 빈 구성에 해당)
const constants = require('./config/constants');
const { MemberRepository } = require('./repository/member-repository');
const { PostRepository } = require('./repository/post-repository');
const {
  CategoryRepository,
  CommentRepository,
  AttachmentRepository,
  AuditRepository,
  NotificationRepository
} = require('./repository/simple-repositories');
const { seedData } = require('./repository/seed');
const { AuditService } = require('./service/audit-service');
const { NotificationService } = require('./service/notification-service');
const { ContentPolicy } = require('./service/content-policy');
const { MemberService } = require('./service/member-service');
const { CategoryService } = require('./service/category-service');
const { ViewCountBuffer } = require('./service/view-count-buffer');
const { PostService } = require('./service/post-service');
const { CommentService } = require('./service/comment-service');
const { AttachmentService } = require('./service/attachment-service');
const { SearchService } = require('./service/search-service');
const { StatisticsService } = require('./service/statistics-service');
const { ReportService } = require('./service/report-service');
const { parseNetworks } = require('./support/ip-matcher');

function createContainer(config) {
  const memberRepository = new MemberRepository();
  const postRepository = new PostRepository();
  const categoryRepository = new CategoryRepository();
  const commentRepository = new CommentRepository();
  const attachmentRepository = new AttachmentRepository();

  const auditService = new AuditService(new AuditRepository());
  const notificationService = new NotificationService(new NotificationRepository());
  const contentPolicy = new ContentPolicy({ bannedWords: config.bannedWords });
  const memberService = new MemberService({ memberRepository, auditService, sessionTtlMs: config.sessionTtlMs, clock: config.clock });
  const categoryService = new CategoryService(categoryRepository, auditService);
  const viewCountBuffer = new ViewCountBuffer(postRepository, constants.VIEW_FLUSH_INTERVAL_MS);
  const postService = new PostService({ postRepository, categoryService, contentPolicy, viewCountBuffer, auditService });

  const container = {
    config,
    adminNetworks: parseNetworks(config.adminNetworks),
    memberRepository,
    postRepository,
    categoryRepository,
    commentRepository,
    attachmentRepository,
    auditService,
    notificationService,
    contentPolicy,
    memberService,
    categoryService,
    viewCountBuffer,
    postService,
    commentService: new CommentService({ commentRepository, postService, notificationService }),
    attachmentService: new AttachmentService({ attachmentRepository, postService, dataDir: config.dataDir }),
    searchService: new SearchService(postRepository),
    statisticsService: new StatisticsService({ memberRepository, postRepository, commentRepository }),
    reportService: new ReportService({ postRepository, categoryRepository, memberRepository })
  };
  if (config.seed) {
    seedData(container);
  }
  return container;
}

module.exports = { createContainer };
