package com.example.board.legacy;

import java.util.List;

/** 구 배포본(자바 8)의 댓글 집계. 원본 그대로 release 8 로 컴파일한다. */
public final class LegacyCounts {

    private LegacyCounts() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    public static int countVisible(List<String> comments) {
        return _(comments);
    }

    // [BadCode][STY-16] 밑줄 한 글자 '_' 를 메서드 이름으로 사용 (자바 9 부터 키워드)
    private static int _(List<String> comments) {
        int visible = 0;
        for (String comment : comments) {
            if (!comment.trim().isEmpty()) {
                visible++;
            }
        }
        return visible;
    }
}
