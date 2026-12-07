package com.example.board.support;

import java.text.SimpleDateFormat;
import java.util.Date;

/** 게시글 작성일 표시. */
public class PostDates {

    public String formatCreated(Date created) {
        // [GoodCode][STR-16] 소문자 yyyy 사용
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        return fmt.format(created);
    }
}
