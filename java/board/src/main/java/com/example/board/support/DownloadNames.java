package com.example.board.support;

/** 첨부 다운로드 파일명 정리. */
public class DownloadNames {

    public String lowerName(String fileName) {
        String name = fileName.isEmpty() ? null : fileName.trim();
        // [GoodCode][NUL-06] null 검사 후 역참조
        return name == null ? "" : name.toLowerCase();
    }
}
