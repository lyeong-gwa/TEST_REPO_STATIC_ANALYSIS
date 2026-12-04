package com.example.board.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.board.domain.Attachment;

@SpringBootTest(properties = "board.upload.directory=target/test-uploads")
class AttachmentServiceTest {

    private static final long AUTHOR_ID = 2L;
    private static final long POST_ID = 2L;

    @Autowired
    private AttachmentService attachmentService;

    @Test
    void storesLoadsAndPreviewsTextFile() {
        byte[] content = "0123456789abcdef".getBytes(StandardCharsets.UTF_8);
        Attachment saved = attachmentService.store(AUTHOR_ID, POST_ID, "memo.txt", new ByteArrayInputStream(content));

        assertThat(saved.getSize()).isEqualTo(16L);
        assertThat(attachmentService.load(saved.getId())).isEqualTo(content);
        assertThat(attachmentService.preview(saved.getId(), 10, 3)).isEqualTo("abc");
        assertThat(attachmentService.listAttachments(POST_ID)).extracting(Attachment::getId).contains(saved.getId());

        attachmentService.delete(AUTHOR_ID, saved.getId());
        assertThatThrownBy(() -> attachmentService.getAttachment(saved.getId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void rejectsDisallowedExtension() {
        assertThatThrownBy(() -> attachmentService.store(AUTHOR_ID, POST_ID, "run.exe",
                new ByteArrayInputStream(new byte[] {1})))
                .isInstanceOf(InvalidInputException.class);
    }

    @Test
    void rejectsUploadToOthersPost() {
        assertThatThrownBy(() -> attachmentService.store(3L, POST_ID, "memo.txt",
                new ByteArrayInputStream(new byte[] {1})))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void previewOutOfRangeIsRejected() {
        Attachment saved = attachmentService.store(AUTHOR_ID, POST_ID, "short.txt",
                new ByteArrayInputStream(new byte[] {65, 66}));

        assertThatThrownBy(() -> attachmentService.preview(saved.getId(), 5, 1))
                .isInstanceOf(InvalidInputException.class);
    }
}
