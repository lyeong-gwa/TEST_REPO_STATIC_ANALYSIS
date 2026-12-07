package com.example.board.service;

/** 첨부 미리보기 확장 클래스 존재 여부 확인. */
public class ExtensionLoader {

    public boolean isAvailable(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        // [BadCode][EXC-12] 앞의 catch 가 ClassNotFoundException 을 이미 잡아 도달할 수 없는 catch
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}
