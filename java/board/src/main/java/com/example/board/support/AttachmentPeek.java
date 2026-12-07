package com.example.board.support;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/** 첨부파일 첫 바이트로 형식을 미리 확인한다. */
public class AttachmentPeek {

    public int readFirstByte(File attachment) throws IOException {
        // [BadCode][RES-02] 스트림을 닫지 않음
        FileInputStream in = new FileInputStream(attachment);
        int first = in.read();
        return first;
    }
}
