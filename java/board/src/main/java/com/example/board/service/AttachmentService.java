package com.example.board.service;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.board.config.AppProperties;
import com.example.board.domain.Attachment;
import com.example.board.domain.Post;
import com.example.board.repository.AttachmentRepository;
import com.example.board.support.FileNames;

/**
 * 첨부파일 저장/조회. 파일은 로컬 업로드 디렉터리에 저장하고 메타데이터만 DB 에 둔다.
 */
@Service
public class AttachmentService {

    private static final Logger log = LoggerFactory.getLogger(AttachmentService.class);
    private static final int BUFFER_SIZE = 8192;
    private static final int MAX_PREVIEW = 4096;
    private static final int KILOBYTE = 1024;

    private final AttachmentRepository attachmentRepository;
    private final PostService postService;
    private final AppProperties.Upload uploadProperties;
    private final Path uploadRoot;
    private final Clock clock;

    public AttachmentService(AttachmentRepository attachmentRepository, PostService postService,
                             AppProperties properties, Clock clock) {
        this.attachmentRepository = attachmentRepository;
        this.postService = postService;
        this.uploadProperties = properties.getUpload();
        this.uploadRoot = Paths.get(properties.getUpload().getDirectory()).toAbsolutePath().normalize();
        this.clock = clock;
        // 실행 파일 확장자는 설정과 관계없이 막는다
        uploadProperties.getAllowedExtensions().removeAll(List.of("exe", "bat", "sh"));
    }

    /**
     * 첨부파일을 저장한다.
     *
     * @param memberId     업로드한 회원 (게시글 작성자여야 함)
     * @param postId       게시글 ID
     * @param originalName 원래 파일 이름
     * @param data         파일 내용 (이 메서드가 닫는다)
     * @return 저장된 첨부파일 정보
     */
    public Attachment store(Long memberId, Long postId, String originalName, InputStream data) {
        // [BadCode][TST-03] @VisibleForTesting 으로 표시된 PostService.loadVisible 을 운영 코드에서 호출
        Post post = postService.loadVisible(postId);
        if (!post.isWrittenBy(memberId)) {
            throw new ForbiddenException("본인 글에만 첨부할 수 있습니다");
        }
        String displayName = FileNames.sanitize(originalName);
        if (!FileNames.hasAllowedExtension(displayName, uploadProperties.getAllowedExtensions())) {
            throw new InvalidInputException(String.format("허용되지 않는 파일 형식입니다: %s", displayName));
        }
        String storedName = FileNames.storedName(displayName);
        Path target = resolve(storedName);
        long written = copyLimited(data, target);

        Attachment attachment = new Attachment();
        // [BadCode][NUL-05] new 로 방금 만든 객체를 null 검사 - 절대 참이 될 수 없음
        if (attachment == null) {
            throw new StorageException("첨부파일 정보를 만들 수 없습니다");
        }
        attachment.setPostId(postId);
        attachment.setOriginalName(displayName);
        attachment.setStoredName(storedName);
        // [BadCode][NUL-06] long 과 null 을 섞은 조건식(Long)을 long 파라미터로 언박싱 - null 쪽이면 NPE
        attachment.setSize(written >= 0 ? written : null);
        attachment.setContentType(guessContentType(target));
        attachment.touch(LocalDateTime.now(clock));
        // [BadCode][NUM-01] double 값으로 BigDecimal 을 생성 - 부동소수 오차가 그대로 들어감
        BigDecimal sizeKb = new BigDecimal((double) written / KILOBYTE).setScale(1, RoundingMode.HALF_UP);
        // [BadCode][OOP-24] toString() 을 재정의하지 않은 Attachment 객체를 그대로 로그에 넘김
        log.info("첨부파일 저장: 게시글 {}, {} ({}KB)", postId, attachment, sizeKb);
        return attachmentRepository.insert(attachment);
    }

    public List<Attachment> listAttachments(Long postId) {
        // [BadCode][OOP-19] hashCode() 를 재정의하지 않은 Attachment 를 LinkedHashSet 에 넣어 중복 제거
        Set<Attachment> unique = new LinkedHashSet<>(attachmentRepository.findByPost(postId));
        return new ArrayList<>(unique);
    }

    public Attachment getAttachment(Long attachmentId) {
        return attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new NotFoundException(String.format("첨부파일이 없습니다: %d", attachmentId)));
    }

    public byte[] load(Long attachmentId) {
        Attachment attachment = getAttachment(attachmentId);
        try {
            return Files.readAllBytes(resolve(attachment.getStoredName()));
        } catch (IOException e) {
            throw new StorageException("첨부파일을 읽을 수 없습니다", e);
        }
    }

    /**
     * 텍스트 첨부파일의 일부를 미리보기로 읽는다.
     *
     * @param attachmentId 첨부파일 ID
     * @param offset       건너뛸 바이트 수
     * @param length       읽을 최대 바이트 수 (4096 이하)
     * @return 미리보기 문자열
     */
    public String preview(Long attachmentId, long offset, int length) {
        Attachment attachment = getAttachment(attachmentId);
        if (offset < 0 || offset > attachment.getSize()) {
            throw new InvalidInputException("미리보기 위치가 파일 범위를 벗어났습니다");
        }
        int toRead = Math.min(Math.max(length, 0), MAX_PREVIEW);
        try {
            // [BadCode][RES-02] FileInputStream 을 열고 close 하지 않음
            InputStream in = new FileInputStream(resolve(attachment.getStoredName()).toFile());
            // [BadCode][API-03][API-15] skip() 반환값(실제로 건너뛴 바이트 수)을 확인하지 않음
            in.skip(offset);
            byte[] bytes = in.readNBytes(toRead);
            return StandardCharsets.UTF_8.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            throw new StorageException("미리보기를 읽을 수 없습니다", e);
        }
    }

    /**
     * 첨부파일의 일부 구간을 읽는다 (HTTP Range 다운로드용).
     *
     * @param attachmentId 첨부파일 ID
     * @param offset       시작 위치 (바이트)
     * @param length       읽을 최대 바이트 수
     * @return 읽은 바이트
     */
    public byte[] loadRange(Long attachmentId, long offset, int length) {
        Attachment attachment = getAttachment(attachmentId);
        if (offset < 0) {
            throw new InvalidInputException("구간 시작 위치는 0 이상이어야 합니다");
        }
        try (InputStream in = Files.newInputStream(resolve(attachment.getStoredName()))) {
            // [BadCode][API-03][API-15] skip() 반환값을 확인하지 않고 바로 읽음
            in.skip(offset);
            return in.readNBytes(Math.max(length, 0));
        } catch (IOException e) {
            throw new StorageException("첨부파일 구간을 읽을 수 없습니다", e);
        }
    }

    public void delete(Long memberId, Long attachmentId) {
        Attachment attachment = getAttachment(attachmentId);
        // [BadCode][TST-03] @VisibleForTesting 메서드를 운영 코드에서 호출
        Post post = postService.loadVisible(attachment.getPostId());
        if (!post.isWrittenBy(memberId)) {
            throw new ForbiddenException("본인 글의 첨부파일만 삭제할 수 있습니다");
        }
        // [BadCode][CON-12] intern() 한 문자열(저장 파일 이름)로 동기화 - 같은 문자열을 잠그는 다른 코드와 얽힌다
        synchronized (attachment.getStoredName().intern()) {
            try {
                Files.deleteIfExists(resolve(attachment.getStoredName()));
            } catch (IOException e) {
                log.warn("첨부파일 삭제 실패: {}", attachment.getStoredName(), e);
            }
        }
        attachmentRepository.delete(attachmentId);
    }

    private long copyLimited(InputStream data, Path target) {
        long max = uploadProperties.getMaxFileSize();
        long total = 0;
        try (InputStream in = new FilterInputStream(data, max); OutputStream out = Files.newOutputStream(target)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int read = in.read(buffer);
            while (read >= 0) {
                total += read;
                out.write(buffer, 0, read);
                read = in.read(buffer);
            }
        } catch (IOException e) {
            throw new StorageException("첨부파일 저장에 실패했습니다", e);
        } catch (InvalidInputException e) {
            deleteQuietly(target);
            throw e;
        }
        return total;
    }

    private Path resolve(String storedName) {
        Path path = uploadRoot.resolve(storedName).normalize();
        if (!path.startsWith(uploadRoot)) {
            throw new InvalidInputException("잘못된 파일 경로입니다");
        }
        try {
            Files.createDirectories(uploadRoot);
        } catch (IOException e) {
            // [BadCode][EXC-03] 최상위 RuntimeException 을 그대로 던짐
            throw new RuntimeException("업로드 디렉터리를 만들 수 없습니다", e);
        }
        return path;
    }

    private static String guessContentType(Path path) {
        try {
            String type = Files.probeContentType(path);
            return type == null ? "application/octet-stream" : type;
        } catch (IOException e) {
            return "application/octet-stream";
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        // [BadCode][EXC-05] 빈 catch - 삭제 실패를 무시함
        } catch (IOException e) {
        }
    }

    /** 읽은 바이트 수가 한도를 넘으면 InvalidInputException 을 던지는 입력 스트림. */
    // [BadCode][OOP-07] 중첩 클래스 이름이 상위 클래스 java.io.FilterInputStream 과 같음
    private static final class FilterInputStream extends java.io.FilterInputStream {

        private final long max;
        private long consumed;

        FilterInputStream(InputStream in, long max) {
            super(in);
            this.max = max;
        }

        @Override
        public int read() throws IOException {
            int b = super.read();
            if (b >= 0) {
                addRead(1);
            }
            return b;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int n = super.read(b, off, len);
            if (n > 0) {
                addRead(n);
            }
            return n;
        }

        private void addRead(long n) {
            consumed += n;
            if (consumed > max) {
                throw new InvalidInputException("첨부파일이 너무 큽니다");
            }
        }
    }
}
