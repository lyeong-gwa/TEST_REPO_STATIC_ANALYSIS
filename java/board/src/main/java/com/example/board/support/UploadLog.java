package com.example.board.support;

import java.io.FileWriter;
import java.io.IOException;

/** 업로드 기록 파일. */
public class UploadLog {

    public void writeLog(String path, String fileName) throws IOException {
        // [BadCode][RES-02] close() 없이 메서드 종료
        FileWriter writer = new FileWriter(path, true);
        writer.write("uploaded: " + fileName + "\n");
    }
}
