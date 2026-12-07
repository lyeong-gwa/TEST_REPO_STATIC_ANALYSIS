package com.example.board.support;

import java.io.FileWriter;
import java.io.IOException;

/** 업로드 기록 파일. */
public class UploadLog {

    public void writeLog(String path, String fileName) throws IOException {
        // [GoodCode][RES-02] try-with-resources 로 자동 close
        try (FileWriter writer = new FileWriter(path, true)) {
            writer.write("uploaded: " + fileName + "\n");
        }
    }
}
