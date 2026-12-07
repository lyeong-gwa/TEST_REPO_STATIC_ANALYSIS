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
        // [GoodCode][API-14] 명시적 정리 메서드를 호출
        stream.release();
    }
}
