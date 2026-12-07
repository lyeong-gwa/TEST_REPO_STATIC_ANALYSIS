package com.example.board.support;

/** 첨부 다운로드 파일명 정리. */
public class DownloadNames {

    public String lowerName(String fileName) {
        // [BadCode][NUL-06] 빈 문자열이면 null 이 되는 식을 바로 역참조
        return (fileName.isEmpty() ? null : fileName.trim()).toLowerCase();
    }
}
