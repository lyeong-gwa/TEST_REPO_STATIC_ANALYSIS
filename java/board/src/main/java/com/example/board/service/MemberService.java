package com.example.board.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.board.domain.Member;
import com.example.board.domain.MemberRole;
import com.example.board.repository.MemberRepository;
import com.example.board.support.PasswordHasher;
import com.example.board.support.TextUtils;

/**
 * 회원 가입, 로그인, 정보 변경.
 */
@Service
public class MemberService {

    private static final Logger log = LoggerFactory.getLogger(MemberService.class);
    private static final Pattern LOGIN_ID = Pattern.compile("[a-z][a-z0-9_]{3,19}");
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_NICKNAME_LENGTH = 20;

    private final MemberRepository memberRepository;
    private final PasswordHasher passwordHasher;
    private final AuditService auditService;
    private final Clock clock;
    private final Object joinLock;

    public MemberService(MemberRepository memberRepository, PasswordHasher passwordHasher, AuditService auditService,
                         Clock clock) {
        this.memberRepository = memberRepository;
        this.passwordHasher = passwordHasher;
        this.auditService = auditService;
        this.clock = clock;
        this.joinLock = new Object();
    }

    /**
     * 회원 가입.
     *
     * @param loginId     로그인 ID (영문 소문자로 시작, 4~20자)
     * [GoodCode][DOC-02] @param 이름을 실제 매개변수 이름과 맞춤
     * @param rawPassword 비밀번호 (8자 이상)
     * @param nickname    별명
     * @param email       이메일
     * @return 저장된 회원
     * @throws DuplicateException 이미 사용 중인 로그인 ID 일 때
     */
    public Member join(String loginId, String rawPassword, String nickname, String email) {
        validateLoginId(loginId);
        // [GoodCode][STR-09] 자리표시자와 인자 수를 맞춘 SLF4J 로그
        log.debug("가입 요청: loginId={}, nickname={}, email={}", loginId, nickname, email);
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new InvalidInputException("비밀번호는 8자 이상이어야 합니다");
        }
        String cleanNickname = normalizeNickname(nickname);
        Member saved;
        // [GoodCode][CON-12] 가입 처리 전용 잠금 객체로 동기화
        synchronized (joinLock) {
            if (memberRepository.existsByLoginId(loginId)) {
                throw new DuplicateException(String.format("이미 사용 중인 로그인 ID 입니다: %s", loginId));
            }
            Member member = new Member(loginId, cleanNickname, email);
            member.setPasswordHash(passwordHasher.hash(rawPassword));
            member.touch(LocalDateTime.now(clock));
            saved = memberRepository.insert(member);
        }
        Member member = new Member(loginId, cleanNickname, email);
        member.setPasswordHash(passwordHasher.hash(rawPassword));
        member.touch(LocalDateTime.now(clock));
        Member saved = memberRepository.insert(member);
        log.info("회원 가입: id={}, loginId={}", saved.getId(), loginId);
        return saved;
    }

    /** 로그인. 실패는 감사 로그에 남긴다. */
    public Member login(String loginId, String rawPassword, String clientIp) {
        Member member = memberRepository.findByLoginId(loginId).orElse(null);
        if (member != null && member.getPasswordHash() == null) {
            // [GoodCode][EXC-03] 상황에 맞는 구체적인 예외 사용
            throw new IllegalStateException(String.format("비밀번호 정보가 없는 회원입니다: %s", loginId));
        }
        if (member == null || !member.isActive() || !passwordHasher.matches(rawPassword, member.getPasswordHash())) {
            auditService.record(null, "LOGIN_FAILED", loginId, clientIp);
            throw new ForbiddenException("로그인 ID 또는 비밀번호가 올바르지 않습니다");
        }
        auditService.record(member.getId(), "LOGIN", loginId, clientIp);
        return member;
    }

    public Member getMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException(String.format("회원이 없습니다: %d", memberId)));
    }

    public List<Member> listMembers() {
        return memberRepository.findAll();
    }

    public Member changeNickname(Long memberId, String nickname) {
        Member member = getMember(memberId);
        member.setNickname(normalizeNickname(nickname));
        member.touch(LocalDateTime.now(clock));
        memberRepository.update(member);
        return member;
    }

    /** 관리자가 회원 권한을 바꾼다. */
    public Member changeRole(Long adminId, Long memberId, MemberRole role) {
        Member admin = getMember(adminId);
        if (!admin.isAdmin()) {
            throw new ForbiddenException("관리자만 권한을 변경할 수 있습니다");
        }
        Member member = getMember(memberId);
        member.setRole(role);
        member.touch(LocalDateTime.now(clock));
        memberRepository.update(member);
        auditService.record(adminId, "CHANGE_ROLE", String.format("member:%d:%s", memberId, role.name()), null);
        return member;
    }

    public void deactivate(Long adminId, Long memberId) {
        Member admin = getMember(adminId);
        if (!admin.isAdmin()) {
            throw new ForbiddenException("관리자만 회원을 정지할 수 있습니다");
        }
        Member member = getMember(memberId);
        member.setActive(false);
        member.touch(LocalDateTime.now(clock));
        memberRepository.update(member);
        auditService.record(adminId, "DEACTIVATE", String.format("member:%d", memberId), null);
    }

    private static void validateLoginId(String loginId) {
        // [GoodCode][NUL-04] null 도 형식 오류로 보고 업무 예외로 알림
        if (loginId == null || !LOGIN_ID.matcher(loginId).matches()) {
            throw new InvalidInputException("로그인 ID 형식이 올바르지 않습니다");
        }
    }

    private static String normalizeNickname(String nickname) {
        // [GoodCode][STR-04] 새 문자열을 만들지 않는 공백 검사
        if (TextUtils.isBlank(nickname)) {
            throw new InvalidInputException("별명을 입력하세요");
        }
        String trimmed = nickname.strip();
        if (trimmed.length() > MAX_NICKNAME_LENGTH) {
            throw new InvalidInputException("별명은 20자 이하로 입력하세요");
        }
        return trimmed;
    }
}
