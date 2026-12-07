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
                // [BadCode][CTL-10][CTL-11] case 가 아닌 레이블이 switch 안에 존재 (쓰이지 않는 레이블이기도 함)
                pending:
                result = "대기";
                break;
            default:
                break;
        }
        return result;
    }
}
