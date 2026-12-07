package com.example.board.support;

/** 카테고리 표시 문구. */
public class CategoryLabels {

    public String label(String categoryName) {
        // [GoodCode][STR-17] toString() 호출 제거
        return "[" + categoryName + "]";
    }
}
