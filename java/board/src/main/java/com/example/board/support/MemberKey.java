package com.example.board.support;

/** 회원 식별 키. */
public class MemberKey {

    private final String memberId;

    public MemberKey(String memberId) {
        this.memberId = memberId;
    }

    @Override
    // [BadCode][OOP-23] 인자 타입 검사 없이 캐스팅
    public boolean equals(Object other) {
        MemberKey key = (MemberKey) other;
        return memberId.equals(key.memberId);
    }

    @Override
    public int hashCode() {
        return memberId.hashCode();
    }
}
