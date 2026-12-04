package com.example.board.web;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.example.board.config.BoardDefaults;
import com.example.board.domain.AuditEvent;
import com.example.board.domain.MemberRole;
import com.example.board.repository.DailyCount;
import com.example.board.service.AuditService;
import com.example.board.service.InvalidInputException;
import com.example.board.service.MemberService;
import com.example.board.service.PostService;
import com.example.board.service.ReportService;
import com.example.board.service.StatisticsService;
import com.example.board.service.StatisticsSnapshot;
import com.example.board.support.DateUtils;
import com.example.board.web.dto.MemberResponse;

/**
 * 관리자 API. AdminIpInterceptor 가 허용된 IP 에서만 접근하도록 막는다.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final int DEFAULT_AUDIT_LIMIT = 100;

    private final StatisticsService statisticsService;
    private final AuditService auditService;
    private final PostService postService;
    private final MemberService memberService;
    private final ReportService reportService;

    public AdminController(StatisticsService statisticsService, AuditService auditService, PostService postService,
                           MemberService memberService, ReportService reportService) {
        this.statisticsService = statisticsService;
        this.auditService = auditService;
        this.postService = postService;
        this.memberService = memberService;
        this.reportService = reportService;
    }

    @GetMapping("/stats")
    public StatisticsSnapshot stats() {
        return statisticsService.snapshot();
    }

    @GetMapping("/stats/daily")
    public List<DailyCount> daily(@RequestParam String from, @RequestParam String to) {
        LocalDate start = DateUtils.parseDate(from)
                .orElseThrow(() -> new InvalidInputException("from 은 yyyy-MM-dd 형식이어야 합니다"));
        LocalDate end = DateUtils.parseDate(to)
                .orElseThrow(() -> new InvalidInputException("to 는 yyyy-MM-dd 형식이어야 합니다"));
        return statisticsService.dailyPosts(start, end);
    }

    @GetMapping("/audit")
    public List<AuditEvent> audit(@RequestParam(required = false) String action,
                                  @RequestParam(required = false) String limit) {
        int max = DEFAULT_AUDIT_LIMIT;
        if (limit != null) {
            try {
                // [GoodCode][EXC-04] NumberFormatException 을 잡아 입력 오류로 변환
                max = Integer.parseInt(limit);
            } catch (NumberFormatException e) {
                throw new InvalidInputException("limit 은 숫자여야 합니다");
            }
        }
        if (action == null) {
            return auditService.recent(max);
        }
        return auditService.byAction(action, max);
    }

    @GetMapping("/members")
    public List<MemberResponse> members() {
        return memberService.listMembers().stream().map(MemberResponse::from).collect(Collectors.toList());
    }

    @PostMapping("/posts/{postId}/hide")
    public void hide(@PathVariable Long postId, @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long adminId,
                     @RequestBody Map<String, String> body) {
        postService.hide(adminId, postId, body.getOrDefault("reason", "운영 정책 위반"));
    }

    @PatchMapping("/members/{memberId}/role")
    public MemberResponse changeRole(@PathVariable Long memberId,
                                     @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long adminId,
                                     @RequestBody Map<String, String> body) {
        String roleName = body.get("role");
        if (roleName == null) {
            throw new InvalidInputException("role 을 지정하세요");
        }
        MemberRole role;
        // [GoodCode][CTL-03] 알 수 없는 값은 default 에서 처리
        switch (roleName) {
            case "USER":
                role = MemberRole.USER;
                break;
            case "MANAGER":
                role = MemberRole.MANAGER;
                break;
            case "ADMIN":
                role = MemberRole.ADMIN;
                break;
            default:
                throw new InvalidInputException("role 은 USER, MANAGER, ADMIN 중 하나여야 합니다");
        }
        return MemberResponse.from(memberService.changeRole(adminId, memberId, role));
    }

    @PostMapping("/members/{memberId}/deactivate")
    public void deactivate(@PathVariable Long memberId, @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long adminId) {
        memberService.deactivate(adminId, memberId);
    }

    @GetMapping("/reports/posts.csv")
    public ResponseEntity<StreamingResponseBody> exportCsv(@RequestParam Long categoryId) {
        StreamingResponseBody body = out -> reportService.exportPostsCsv(categoryId, out);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=posts.csv")
                .contentType(new MediaType("text", "csv"))
                .body(body);
    }

    @GetMapping(value = "/reports/monthly", produces = MediaType.TEXT_PLAIN_VALUE)
    public String monthly(@RequestParam String month) {
        YearMonth yearMonth;
        try {
            yearMonth = YearMonth.parse(month);
        // [GoodCode][EXC-05] 형식 오류를 입력 오류로 변환
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("month 는 yyyy-MM 형식이어야 합니다");
        }
        return reportService.monthlySummary(yearMonth);
    }
}
