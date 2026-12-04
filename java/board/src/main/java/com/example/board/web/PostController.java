package com.example.board.web;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.board.config.AppProperties;
import com.example.board.config.BoardDefaults;
import com.example.board.domain.Post;
import com.example.board.service.InvalidInputException;
import com.example.board.service.PostService;
import com.example.board.support.ClientIpResolver;
import com.example.board.support.PageQuery;
import com.example.board.support.RequestRateLimiter;
import com.example.board.web.dto.PageResponse;
import com.example.board.web.dto.PostCreateRequest;
import com.example.board.web.dto.PostResponse;
import com.example.board.web.dto.PostSummaryResponse;
import com.example.board.web.dto.PostUpdateRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 게시글 API.
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final AppProperties properties;
    private final ClientIpResolver clientIpResolver;
    private final RequestRateLimiter writeRateLimiter;
    private final Clock clock;

    public PostController(PostService postService, AppProperties properties, ClientIpResolver clientIpResolver,
                          RequestRateLimiter writeRateLimiter, Clock clock) {
        this.postService = postService;
        this.properties = properties;
        this.clientIpResolver = clientIpResolver;
        this.writeRateLimiter = writeRateLimiter;
        this.clock = clock;
    }

    @GetMapping
    public PageResponse<PostSummaryResponse> list(@RequestParam Long categoryId,
                                                  @RequestParam(required = false) String page,
                                                  @RequestParam(required = false) String size) {
        PageQuery query = PageQuery.parse(page, size, properties.getPageSize(), properties.getMaxPageSize());
        LocalDateTime now = LocalDateTime.now(clock);
        List<PostSummaryResponse> items = postService.listPosts(categoryId, query).stream()
                .map(p -> PostSummaryResponse.of(p, now))
                .collect(Collectors.toList());
        return PageResponse.of(items, query, postService.countPosts(categoryId));
    }

    @GetMapping("/popular")
    public List<PostSummaryResponse> popular(@RequestParam(required = false) Integer limit) {
        LocalDateTime now = LocalDateTime.now(clock);
        return postService.popular(limit).stream()
                .map(p -> PostSummaryResponse.of(p, now))
                .collect(Collectors.toList());
    }

    @GetMapping("/{postId}")
    public PostResponse get(@PathVariable Long postId,
                            @RequestHeader(value = BoardDefaults.MEMBER_ID_HEADER, required = false) Long memberId,
                            HttpServletRequest request) {
        // [BadCode][NUM-03][NUM-05] 문자열로 바꾸려고 new Long(..) 으로 래퍼 객체를 새로 만듦
        String viewerKey = memberId == null ? clientIpResolver.resolve(request) : String.valueOf(new Long(memberId));
        Post post = postService.getPost(postId, viewerKey);
        return PostResponse.of(post, postService.currentViewCount(post));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse create(@RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long memberId,
                               @Valid @RequestBody PostCreateRequest body, HttpServletRequest request) {
        checkRate(request);
        Post post = postService.create(memberId, body.categoryId(), body.title(), body.content(), body.tags());
        return PostResponse.of(post, 0);
    }

    @PutMapping("/{postId}")
    public PostResponse update(@PathVariable Long postId,
                               @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long memberId,
                               @Valid @RequestBody PostUpdateRequest body) {
        Post post = postService.update(memberId, postId, body.title(), body.content(), body.tags());
        return PostResponse.of(post, postService.currentViewCount(post));
    }

    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long postId, @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long memberId) {
        postService.delete(memberId, postId);
    }

    @PostMapping("/{postId}/like")
    public int like(@PathVariable Long postId, @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long memberId) {
        return postService.like(memberId, postId);
    }

    private void checkRate(HttpServletRequest request) {
        String clientIp = clientIpResolver.resolve(request);
        int remaining = 1;
        if (!writeRateLimiter.tryAcquire(clientIp, clock.millis()))
            // [BadCode][STY-03] 중괄호 없는 if 본문과 다음 문장이 같은 들여쓰기
            remaining = 0;
            rejectIfExhausted(remaining);
    }

    private static void rejectIfExhausted(int remaining) {
        if (remaining <= 0) {
            throw new InvalidInputException("잠시 후 다시 시도하세요 (글쓰기 횟수 제한)");
        }
    }
}
