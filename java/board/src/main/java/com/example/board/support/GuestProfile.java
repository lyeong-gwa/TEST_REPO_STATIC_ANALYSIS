package com.example.board.support;

/** 비회원 작성자 정보. */
public class GuestProfile {

    private String name;
    private int age;

    public GuestProfile(String name, int age) {
        // [GoodCode][STY-06] 필드에 매개변수 값을 대입
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
