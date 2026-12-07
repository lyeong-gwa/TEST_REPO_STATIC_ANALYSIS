package com.example.board.support;

import java.io.File;

/** 게시판별 업로드 폴더 준비. */
public class UploadDirectories {

    public File prepare(File root, String boardName) {
        File dir = new File(root, boardName);
        // [BadCode][API-15] mkdir() 의 성공 여부(반환값)를 무시
        dir.mkdir();
        return dir;
    }
}
