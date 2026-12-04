package com.example.board.web.dto;

import com.example.board.domain.Attachment;

/**
 * 첨부파일 정보 응답.
 *
 * @param id           첨부파일 ID
 * @param originalName 원래 파일 이름
 * @param size         크기 (바이트)
 * @param contentType  MIME 타입
 */
public record AttachmentResponse(Long id, String originalName, long size, String contentType) {

    public static AttachmentResponse from(Attachment attachment) {
        return new AttachmentResponse(attachment.getId(), attachment.getOriginalName(), attachment.getSize(),
                attachment.getContentType());
    }
}
