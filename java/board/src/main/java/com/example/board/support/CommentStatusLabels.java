package com.example.board.support;

/** 댓글 상태 코드의 표시 문구. */
public class CommentStatusLabels {

    public String describe(int status) {
        String result = "unknown";
        switch (status) {
            case 1:
                result = "등록";
                break;
            case 2:
                // [GoodCode][CTL-10][CTL-11] 불필요한 레이블을 제거
                result = "대기";
                break;
            default:
                break;
        }
        return result;
    }
}
