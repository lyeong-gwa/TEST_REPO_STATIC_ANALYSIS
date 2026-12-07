package com.example.board.support;

import java.text.SimpleDateFormat;
import java.util.Date;

/** 게시글 작성일 표시. */
public class PostDates {

    public String formatCreated(Date created) {
        // [BadCode][STR-16] 연도에 week year(Y) 사용
        SimpleDateFormat fmt = new SimpleDateFormat("YYYY-MM-dd");
        return fmt.format(created);
    }
}
