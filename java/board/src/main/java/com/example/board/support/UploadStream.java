package com.example.board.support;

/** 업로드 중인 첨부 스트림의 열림 상태. */
public class UploadStream {

    private boolean opened = true;

    public void release() {
        opened = false;
    }

    @Override
    protected void finalize() {
        release();
    }

    public boolean isOpened() {
        return opened;
    }

    public void closeAfterUpload(UploadStream stream) {
        // [BadCode][API-14] GC 용 finalize() 를 직접 호출
        stream.finalize();
    }
}
