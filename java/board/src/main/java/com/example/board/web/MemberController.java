package com.example.board.web;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.board.config.BoardDefaults;
import com.example.board.domain.Member;
import com.example.board.domain.Notification;
import com.example.board.service.ForbiddenException;
import com.example.board.service.MemberService;
import com.example.board.service.NotificationService;
import com.example.board.service.PostService;
import com.example.board.support.ClientIpResolver;
import com.example.board.web.dto.LoginRequest;
import com.example.board.web.dto.MemberJoinRequest;
import com.example.board.web.dto.MemberResponse;
import com.example.board.web.dto.PostSummaryResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 회원 API.
 */
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;
    private final PostService postService;
    private final NotificationService notificationService;
    private final ClientIpResolver clientIpResolver;
    private final Clock clock;

    public MemberController(MemberService memberService, PostService postService,
                            NotificationService notificationService, ClientIpResolver clientIpResolver,
                            Clock clock) {
        this.memberService = memberService;
        this.postService = postService;
        this.notificationService = notificationService;
        this.clientIpResolver = clientIpResolver;
        this.clock = clock;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse join(@Valid @RequestBody MemberJoinRequest request) {
        Member member = memberService.join(request.loginId(), request.password(), request.nickname(),
                request.email());
        return MemberResponse.from(member);
    }

    @PostMapping("/login")
    public MemberResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        Member member = memberService.login(request.loginId(), request.password(),
                clientIpResolver.resolve(httpRequest));
        return MemberResponse.from(member);
    }

    @GetMapping("/{memberId}")
    public MemberResponse get(@PathVariable Long memberId) {
        return MemberResponse.from(memberService.getMember(memberId));
    }

    @PatchMapping("/{memberId}/nickname")
    public MemberResponse changeNickname(@PathVariable Long memberId,
                                         @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long requesterId,
                                         @RequestBody Map<String, String> body) {
        // [BadCode][NUL-01] equals(null) 로 null 검사
        if (requesterId.equals(null) || !memberId.equals(requesterId)) {
            throw new ForbiddenException("본인 정보만 수정할 수 있습니다");
        }
        return MemberResponse.from(memberService.changeNickname(memberId, body.get("nickname")));
    }

    @GetMapping("/{memberId}/notifications")
    public List<Notification> notifications(@PathVariable Long memberId,
                                            @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long requesterId) {
        // [BadCode][NUM-05] 이미 Long 인 값을 Long.valueOf 로 다시 감쌈
        if (!Long.valueOf(memberId.longValue()).equals(requesterId)) {
            throw new ForbiddenException("본인 알림만 볼 수 있습니다");
        }
        return notificationService.inbox(memberId);
    }

    @GetMapping("/{memberId}/posts")
    public List<PostSummaryResponse> posts(@PathVariable Long memberId) {
        LocalDateTime now = LocalDateTime.now(clock);
        return postService.postsOf(memberId).stream()
                .filter(p -> p.getStatus().isVisible())
                .map(p -> PostSummaryResponse.of(p, now))
                .collect(Collectors.toList());
    }
}
