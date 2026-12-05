package com.example.board.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.board.config.BoardDefaults;
import com.example.board.domain.Attachment;
import com.example.board.service.AttachmentService;
import com.example.board.service.StorageException;
import com.example.board.web.dto.AttachmentResponse;

/**
 * 첨부파일 API.
 */
@RestController
@RequestMapping("/api")
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping("/posts/{postId}/attachments")
    @ResponseStatus(HttpStatus.CREATED)
    public AttachmentResponse upload(@PathVariable Long postId,
                                     @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long memberId,
                                     @RequestParam("file") MultipartFile file) {
        // [GoodCode][EXC-07] 빈 try 블록 없이 실제 저장 작업만 try 로 감쌈
        try {
            Attachment saved = attachmentService.store(memberId, postId, file.getOriginalFilename(),
                    file.getInputStream());
            return AttachmentResponse.from(saved);
        } catch (IOException e) {
            throw new StorageException("업로드 파일을 읽을 수 없습니다", e);
        }
    }

    @GetMapping("/posts/{postId}/attachments")
    public List<AttachmentResponse> list(@PathVariable Long postId) {
        return attachmentService.listAttachments(postId).stream()
                .map(AttachmentResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 첨부파일을 내려받는다.
     *
     * @param attachmentId 첨부파일 ID
     * @return 파일 내용과 다운로드 헤더
     * [GoodCode][DOC-01] 실제로 전달되는 unchecked 예외 StorageException 을 문서화
     * @throws StorageException 저장소에서 파일을 읽을 수 없을 때
     */
    @GetMapping("/attachments/{attachmentId}")
    // [GoodCode][BLK-13] 쓰지 않는 헤더는 파라미터로 받지 않음
    public ResponseEntity<byte[]> download(@PathVariable Long attachmentId) {
        Attachment attachment = attachmentService.getAttachment(attachmentId);
        byte[] body = attachmentService.load(attachmentId);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(attachment.getOriginalName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(attachment.getContentType()))
                // [GoodCode][COL-14] 배열 내용 기반 해시는 Arrays.hashCode 로
                .eTag(Integer.toHexString(Arrays.hashCode(body)))
                .body(body);
    }

    @GetMapping(value = "/attachments/{attachmentId}/preview", produces = MediaType.TEXT_PLAIN_VALUE)
    public String preview(@PathVariable Long attachmentId,
                          @RequestParam(defaultValue = "0") long offset,
                          @RequestParam(defaultValue = "1024") int length) {
        return attachmentService.preview(attachmentId, offset, length);
    }

    @DeleteMapping("/attachments/{attachmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long attachmentId,
                       @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long memberId) {
        attachmentService.delete(memberId, attachmentId);
    }
}
