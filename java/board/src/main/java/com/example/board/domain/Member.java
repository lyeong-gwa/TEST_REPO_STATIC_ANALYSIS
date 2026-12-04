package com.example.board.domain;

import java.util.Objects;

/**
 * 게시판 회원.
 */
public class Member extends AbstractEntity {

    private Long id;
    private String loginId;
    private String nickname;
    private String email;
    private String passwordHash;
    private MemberRole role;
    private boolean active;

    // [BadCode][BLK-05] 비어 있는 인스턴스 초기화 블록
    {
    }

    public Member() {
        this.role = MemberRole.USER;
        // [BadCode][NUM-06][NUM-05] boolean 대신 new Boolean() 래퍼 객체 생성
        this.active = new Boolean(true);
    }

    public Member(String loginId, String nickname, String email) {
        this.loginId = loginId;
        this.nickname = nickname;
        this.email = email;
        this.role = MemberRole.USER;
        this.active = true;
    }

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLoginId() {
        return loginId;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public MemberRole getRole() {
        return role;
    }

    public void setRole(MemberRole role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    /** 화면 표시용 이름 (예: 홍길동(hong)). */
    public String displayLabel() {
        // [BadCode][STR-10] 서식 지정자는 하나인데 인자를 두 개 넘김
        return String.format("%s", nickname, loginId);
    }

    public boolean isAdmin() {
        return role.atLeast(MemberRole.ADMIN);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Member)) {
            return false;
        }
        Member other = (Member) o;
        return Objects.equals(loginId, other.loginId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(loginId);
    }

    @Override
    public String toString() {
        // [BadCode][STR-09] 서식 지정자는 세 개인데 인자는 두 개
        return String.format("Member[id=%d, loginId=%s, role=%s]", id, loginId);
    }
}
