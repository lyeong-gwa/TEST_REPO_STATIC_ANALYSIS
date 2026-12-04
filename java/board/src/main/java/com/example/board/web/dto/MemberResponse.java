package com.example.board.web.dto;

import com.example.board.domain.Member;
import com.example.board.support.TextUtils;

/**
 * 회원 정보 응답. 이메일은 가려서 내보낸다.
 *
 * @param id       회원 ID
 * @param loginId  로그인 ID
 * @param nickname 별명
 * @param email    가려진 이메일
 * @param role     권한
 * @param active   활성 여부
 */
public record MemberResponse(Long id, String loginId, String nickname, String email, String role, boolean active) {

    public static MemberResponse from(Member member) {
        // [BadCode][STR-06] 빈 문자열 검사를 equals("") 로 함
        String email = member.getEmail().equals("") ? "" : TextUtils.maskEmail(member.getEmail());
        return new MemberResponse(member.getId(), member.getLoginId(), member.getNickname(), email,
                member.getRole().name(), member.isActive());
    }
}
