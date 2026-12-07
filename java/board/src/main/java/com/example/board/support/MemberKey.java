package com.example.board.support;

/** 회원 식별 키. */
public class MemberKey {

    private final String memberId;

    public MemberKey(String memberId) {
        this.memberId = memberId;
    }

    @Override
    // [GoodCode][OOP-23] instanceof 로 인자 타입을 먼저 검사
    public boolean equals(Object other) {
        if (!(other instanceof MemberKey)) {
            return false;
        }
        MemberKey key = (MemberKey) other;
        return memberId.equals(key.memberId);
    }

    @Override
    public int hashCode() {
        return memberId.hashCode();
    }
}
