package com.example.board.support;

/** 비회원 작성자 정보. */
public class GuestProfile {

    private String name;
    private int age;

    public GuestProfile(String name, int age) {
        // [BadCode][STY-06] 매개변수를 자기 자신에게 대입 (this 누락)
        name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
