package com.example.board.service;

/** 첨부 미리보기 확장 클래스 존재 여부 확인. */
public class ExtensionLoader {

    public boolean isAvailable(String className) {
        try {
            Class.forName(className);
            return true;
        // [GoodCode][EXC-12] 도달할 수 없는 상위 예외 catch 절 제거
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
