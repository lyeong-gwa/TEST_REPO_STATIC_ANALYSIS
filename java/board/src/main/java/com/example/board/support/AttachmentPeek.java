package com.example.board.support;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/** 첨부파일 첫 바이트로 형식을 미리 확인한다. */
public class AttachmentPeek {

    public int readFirstByte(File attachment) throws IOException {
        // [GoodCode][RES-02] try-with-resources 로 자동 해제
        try (FileInputStream in = new FileInputStream(attachment)) {
            return in.read();
        }
    }
}
