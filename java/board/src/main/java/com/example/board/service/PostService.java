package com.example.board.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.board.domain.Category;
import com.example.board.domain.Member;
import com.example.board.domain.MemberRole;
import com.example.board.domain.NotificationType;
import com.example.board.domain.Post;
import com.example.board.domain.PostStatus;
import com.example.board.repository.PostRepository;
import com.example.board.support.LruCache;
import com.example.board.support.PageQuery;
import com.example.board.support.TextUtils;
import com.example.board.support.VisibleForTesting;

/**
 * 게시글 작성, 수정, 삭제, 조회.
 */
@Service
public class PostService {

    private static final Logger log = LoggerFactory.getLogger(PostService.class);
    private static final int CACHE_SIZE = 200;
    private static final int MAX_POPULAR = 50;
    private static final int DEFAULT_POPULAR = 10;

    private final PostRepository postRepository;
    private final MemberService memberService;
    private final CategoryService categoryService;
    private final ContentPolicy contentPolicy;
    private final ViewCountBuffer viewCountBuffer;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final Clock clock;
    private final LruCache<Long, Post> cache;

    public PostService(PostRepository postRepository, MemberService memberService, CategoryService categoryService,
                       ContentPolicy contentPolicy, ViewCountBuffer viewCountBuffer,
                       NotificationService notificationService, AuditService auditService, Clock clock) {
        this.postRepository = postRepository;
        this.memberService = memberService;
        this.categoryService = categoryService;
        this.contentPolicy = contentPolicy;
        this.viewCountBuffer = viewCountBuffer;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.clock = clock;
        this.cache = newCache();
    }

    /**
     * 새 글을 게시한다.
     *
     * @param authorId   작성자 ID
     * @param categoryId 분류 ID
     * @param title      제목
     * @param content    본문
     * @param tags       태그 문자열 ("a,b,c")
     * @return 저장된 게시글
     */
    public Post create(Long authorId, Long categoryId, String title, String content, String tags) {
        Member author = memberService.getMember(authorId);
        Category category = categoryService.getCategory(categoryId);
        if (!categoryService.canWrite(category, author)) {
            throw new ForbiddenException(String.format("'%s' 분류에 글을 쓸 권한이 없습니다", category.getName()));
        }
        String cleaned = contentPolicy.checkPost(title, content);
        Post post = new Post();
        // [BadCode][NUL-05] new 로 만든 객체는 null 일 수 없는데 다시 검사
        if (post == null) {
            throw new IllegalStateException("게시글 객체를 만들 수 없습니다");
        }
        post.setAuthorId(authorId);
        post.setCategoryId(categoryId);
        post.setTitle(title.strip());
        post.setContent(cleaned);
        // [BadCode][BLK-04] 나중에 처리하려다 남겨 둔 빈 if 문
        if (tags == null) {
        }
        post.setTags(TextUtils.splitTags(tags));
        post.setStatus(PostStatus.PUBLISHED);
        post.setNotice(author.getRole().atLeast(MemberRole.MANAGER) && "NOTICE".equals(category.getCode()));
        post.touch(LocalDateTime.now(clock));
        Post saved = postRepository.insert(post);
        // [BadCode][OOP-24] toString() 이 없는 Post 객체를 그대로 로그 인자로 넘김
        log.info("게시글 등록: {}, author={}", saved, authorId);
        return saved;
    }

    public Post update(Long memberId, Long postId, String title, String content, String tags) {
        Post post = loadVisible(postId);
        if (!post.isWrittenBy(memberId)) {
            throw new ForbiddenException("본인 글만 수정할 수 있습니다");
        }
        String cleaned = contentPolicy.checkPost(title, content);
        // [BadCode][BLK-11] 이전 제목을 지역 변수에 담아 두기만 하고 한 번도 읽지 않음 (변경 이력 로그를 지운 흔적)
        String previousTitle = post.getTitle();
        // [BadCode][STY-01] 파라미터 title 에 값을 다시 대입
        title = title.strip();
        post.setTitle(title);
        post.setContent(cleaned);
        post.getTags().clear();
        post.getTags().addAll(TextUtils.splitTags(tags));
        post.touch(LocalDateTime.now(clock));
        postRepository.update(post);
        cache.evict(postId);
        return post;
    }

    /** 작성자 본인 또는 관리자만 삭제할 수 있다. 실제로는 상태만 바꾼다. */
    public void delete(Long memberId, Long postId) {
        Post post = loadVisible(postId);
        Member member = memberService.getMember(memberId);
        if (!post.isWrittenBy(memberId)) {
            // [BadCode][CTL-06] 바깥 if 와 합칠 수 있는 중첩 if
            if (!member.isAdmin()) {
                throw new ForbiddenException("삭제 권한이 없습니다");
            }
        }
        changeStatus(post, PostStatus.DELETED);
        auditService.record(memberId, "DELETE_POST", String.format("post:%d", postId), null);
    }

    /** 관리자 숨김 처리. 작성자에게 알림을 보낸다. */
    public void hide(Long adminId, Long postId, String reason) {
        Member admin = memberService.getMember(adminId);
        if (!admin.getRole().atLeast(MemberRole.MANAGER)) {
            throw new ForbiddenException("게시판 관리자만 숨길 수 있습니다");
        }
        Post post = loadVisible(postId);
        changeStatus(post, PostStatus.HIDDEN);
        // [BadCode][STR-10] 형식 문자열이 쓰지 않는 인자(adminId)를 넘김
        String message = String.format("게시글 '%s' 이(가) 숨김 처리되었습니다. 사유: %s", post.getTitle(), reason, adminId);
        notificationService.publish(post.getAuthorId(), adminId, NotificationType.POST_HIDDEN, message);
        auditService.record(adminId, "HIDE_POST", String.format("post:%d", postId), null);
    }

    /**
     * 상세 조회. 작성자 본인의 조회는 세지 않는다. 조회수는 버퍼에 모았다가 나중에 반영되므로 화면에는 대기 중인 조회수를 더해 보여준다.
     *
     * @param postId    게시글 ID
     * @param viewerKey 회원 ID 또는 IP
     * @return 게시글
     */
    public Post getPost(Long postId, String viewerKey) {
        Post post = cache.get(postId).orElseGet(() -> loadVisible(postId));
        cache.put(postId, post);
        // [BadCode][TYP-04] Long 과 String 을 equals 로 비교 (항상 false, 작성자 본인 조회도 집계됨)
        if (!post.getAuthorId().equals(viewerKey)) {
            viewCountBuffer.record(postId, viewerKey);
        }
        return post;
    }

    public int currentViewCount(Post post) {
        return post.getViewCount() + viewCountBuffer.pendingFor(post.getId());
    }

    public List<Post> listPosts(Long categoryId, PageQuery page) {
        return postRepository.findPage(categoryId, PostStatus.PUBLISHED, page.offset(), page.size());
    }

    public int countPosts(Long categoryId) {
        return postRepository.countByCategory(categoryId, PostStatus.PUBLISHED);
    }

    // [BadCode][OOP-09] popular(Integer) 와 박싱 타입만 다른 오버로드 쌍
    public List<Post> popular(int limit) {
        return postRepository.findMostViewed(Math.min(Math.max(limit, 1), MAX_POPULAR));
    }

    /** 요청 파라미터가 없을 수 있는 화면용. null 이면 기본 개수. */
    public List<Post> popular(Integer limit) {
        int size = limit == null ? DEFAULT_POPULAR : limit.intValue();
        return postRepository.findMostViewed(Math.min(Math.max(size, 1), MAX_POPULAR));
    }

    /**
     * 인기글을 상세 조회 캐시에 미리 올려 둔다 (운영자가 이벤트 전에 호출).
     *
     * @param limit 올릴 글 수
     * @return 캐시에 올라간 글 수
     */
    public int warmUp(int limit) {
        cache.clear();
        // [BadCode][STY-05] 필드 cache 와 같은 이름/타입의 지역 변수가 필드를 가림 (필드에는 아무것도 안 들어감)
        LruCache<Long, Post> cache = newCache();
        for (Post post : popular(limit)) {
            cache.put(post.getId(), post);
        }
        return cache.currentSize();
    }

    public List<Post> postsOf(Long authorId) {
        return postRepository.findByAuthor(authorId);
    }

    /** 좋아요. 같은 회원은 한 번만 반영된다. */
    public int like(Long memberId, Long postId) {
        Post post = loadVisible(postId);
        if (post.isWrittenBy(memberId)) {
            throw new InvalidInputException("자신의 글에는 좋아요를 누를 수 없습니다");
        }
        if (postRepository.addLike(postId, memberId)) {
            // [BadCode][NUM-09] null 이 될 일이 없는 값을 박싱 타입 Integer 지역 변수에 담음
            Integer likes = postRepository.countLikes(postId);
            postRepository.updateLikeCount(postId, likes);
            cache.evict(postId);
            return likes;
        }
        return post.getLikeCount();
    }

    private static LruCache<Long, Post> newCache() {
        return new LruCache<>(CACHE_SIZE);
    }

    @VisibleForTesting
    Post loadVisible(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException(String.format("게시글이 없습니다: %d", postId)));
        if (!post.getStatus().isVisible()) {
            throw new NotFoundException(String.format("게시글이 없습니다: %d", postId));
        }
        return post;
    }

    private void changeStatus(Post post, PostStatus status) {
        post.setStatus(status);
        post.touch(LocalDateTime.now(clock));
        postRepository.update(post);
        cache.evict(post.getId());
    }
}
