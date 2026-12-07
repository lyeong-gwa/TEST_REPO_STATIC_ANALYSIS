package com.example.board.support;

/** 카테고리 표시 문구. */
public class CategoryLabels {

    public String label(String categoryName) {
        // [BadCode][STR-17] String 에 불필요한 toString() 호출
        return "[" + categoryName.toString() + "]";
    }
}
