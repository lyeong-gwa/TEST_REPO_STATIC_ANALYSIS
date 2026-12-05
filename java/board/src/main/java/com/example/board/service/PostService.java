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
        // [GoodCode][NUL-05] 새로 만든 객체에는 불필요한 null 검사를 하지 않음
        post.setAuthorId(authorId);
        post.setCategoryId(categoryId);
        post.setTitle(title.strip());
        post.setContent(cleaned);
        // [GoodCode][BLK-04] 빈 if 문 없이 null 태그는 splitTags 가 처리
        post.setTags(TextUtils.splitTags(tags));
        post.setStatus(PostStatus.PUBLISHED);
        post.setNotice(author.getRole().atLeast(MemberRole.MANAGER) && "NOTICE".equals(category.getCode()));
        post.touch(LocalDateTime.now(clock));
        Post saved = postRepository.insert(post);
        // [GoodCode][OOP-24] 객체 대신 식별자를 로그에 남긴다
        log.info("게시글 등록: id={}, author={}", saved.getId(), authorId);
        return saved;
    }

    public Post update(Long memberId, Long postId, String title, String content, String tags) {
        Post post = loadVisible(postId);
        if (!post.isWrittenBy(memberId)) {
            throw new ForbiddenException("본인 글만 수정할 수 있습니다");
        }
        String cleaned = contentPolicy.checkPost(title, content);
        // [GoodCode][STY-01][BLK-11] 파라미터는 바꾸지 않고 정리한 값을 바로 사용, 읽지 않을 지역 변수는 만들지 않음
        post.setTitle(title.strip());
        post.setContent(cleaned);
        post.setTags(TextUtils.splitTags(tags));
        post.touch(LocalDateTime.now(clock));
        postRepository.update(post);
        cache.evict(postId);
        return post;
    }

    /** 작성자 본인 또는 관리자만 삭제할 수 있다. 실제로는 상태만 바꾼다. */
    public void delete(Long memberId, Long postId) {
        Post post = loadVisible(postId);
        Member member = memberService.getMember(memberId);
        // [GoodCode][CTL-06] 두 조건을 하나의 if 로 합침
        if (!post.isWrittenBy(memberId) && !member.isAdmin()) {
            throw new ForbiddenException("삭제 권한이 없습니다");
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
        // [GoodCode][STR-10] 형식 지정자 수만큼만 인자를 넘김
        String message = String.format("게시글 '%s' 이(가) 숨김 처리되었습니다. 사유: %s", post.getTitle(), reason);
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
        // [GoodCode][TYP-04] 같은 타입(String)으로 바꿔 비교
        if (!String.valueOf(post.getAuthorId()).equals(viewerKey)) {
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

    // [GoodCode][OOP-09] 박싱 타입만 다른 오버로드를 두지 않음 (null 허용 버전은 popularOrDefault)
    public List<Post> popular(int limit) {
        return postRepository.findMostViewed(Math.min(Math.max(limit, 1), MAX_POPULAR));
    }

    /** 요청 파라미터가 없을 수 있는 화면용. null 이면 기본 개수. */
    public List<Post> popularOrDefault(Integer limit) {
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
        // [GoodCode][STY-05] 지역 변수를 따로 두지 않고 필드 캐시에 바로 넣음
        List<Post> posts = popular(limit);
        for (Post post : posts) {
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
            // [GoodCode][NUM-09] 원시 타입 int 지역 변수 사용
            int likes = postRepository.countLikes(postId);
            postRepository.updateLikeCount(postId, likes);
            cache.evict(postId);
            return likes;
        }
        return post.getLikeCount();
    }

    private static LruCache<Long, Post> newCache() {
        return new LruCache<>(CACHE_SIZE);
    }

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
