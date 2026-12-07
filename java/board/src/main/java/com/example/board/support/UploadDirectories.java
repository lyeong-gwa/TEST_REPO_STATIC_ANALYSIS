package com.example.board.support;

import java.io.File;

/** 게시판별 업로드 폴더 준비. */
public class UploadDirectories {

    public File prepare(File root, String boardName) {
        File dir = new File(root, boardName);
        // [GoodCode][API-15] 반환값을 확인하고 실패하면 예외 처리
        if (!dir.mkdir() && !dir.isDirectory()) {
            throw new IllegalStateException("디렉터리를 만들 수 없습니다: " + dir);
        }
        return dir;
    }
}
