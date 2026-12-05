package com.example.board.service;

import java.io.FileInputStream;
import java.io.FilterInputStream;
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
import java.util.List;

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
    private final List<String> allowedExtensions;
    private final Object fileLock;

    public AttachmentService(AttachmentRepository attachmentRepository, PostService postService,
                             AppProperties properties, Clock clock) {
        this.attachmentRepository = attachmentRepository;
        this.postService = postService;
        this.uploadProperties = properties.getUpload();
        this.uploadRoot = Paths.get(properties.getUpload().getDirectory()).toAbsolutePath().normalize();
        this.clock = clock;
        // 실행 파일 확장자는 설정과 관계없이 막는다 (설정 목록은 건드리지 않고 사본에서 제거)
        this.allowedExtensions = new ArrayList<>(properties.getUpload().getAllowedExtensions());
        this.allowedExtensions.removeAll(List.of("exe", "bat", "sh"));
        this.fileLock = new Object();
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
        // [GoodCode][TST-03] 테스트 전용 표시가 없는 패키지 공개 메서드 loadVisible 을 호출
        Post post = postService.loadVisible(postId);
        if (!post.isWrittenBy(memberId)) {
            throw new ForbiddenException("본인 글에만 첨부할 수 있습니다");
        }
        String displayName = FileNames.sanitize(originalName);
        if (!FileNames.hasAllowedExtension(displayName, allowedExtensions)) {
            throw new InvalidInputException(String.format("허용되지 않는 파일 형식입니다: %s", displayName));
        }
        String storedName = FileNames.storedName(displayName);
        Path target = resolve(storedName);
        long written = copyLimited(data, target);

        Attachment attachment = new Attachment();
        // [GoodCode][NUL-05] 방금 생성한 객체에는 null 검사를 하지 않는다
        attachment.setPostId(postId);
        attachment.setOriginalName(displayName);
        attachment.setStoredName(storedName);
        // [GoodCode][NUL-06] 원시 long 값을 그대로 넘긴다 (null 이 섞인 조건식 없음)
        attachment.setSize(written);
        attachment.setContentType(guessContentType(target));
        attachment.touch(LocalDateTime.now(clock));
        // [GoodCode][NUM-01] 정수 값으로 BigDecimal 을 만들어 나눈다
        BigDecimal sizeKb = BigDecimal.valueOf(written).divide(BigDecimal.valueOf(KILOBYTE), 1, RoundingMode.HALF_UP);
        // [GoodCode][OOP-24] 객체 대신 표시용 파일 이름을 로그에 남긴다
        log.info("첨부파일 저장: 게시글 {}, {} ({}KB)", postId, displayName, sizeKb);
        return attachmentRepository.insert(attachment);
    }

    public List<Attachment> listAttachments(Long postId) {
        // [GoodCode][OOP-19] DB 가 중복을 막으므로 해시 구조 없이 목록을 그대로 돌려준다
        return attachmentRepository.findByPost(postId);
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
        // [GoodCode][RES-02] try-with-resources 로 스트림을 반드시 닫는다
        try (InputStream in = new FileInputStream(resolve(attachment.getStoredName()).toFile())) {
            // [GoodCode][API-03][API-15] skip() 이 실제로 건너뛴 바이트 수를 확인한다
            long skipped = in.skip(offset);
            if (skipped < offset) {
                return "";
            }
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
            // [GoodCode][API-03][API-15] skip() 인자를 먼저 검증하고, 결과를 확인해 모자라면 빈 배열을 돌려준다
            long skipped = in.skip(offset);
            if (skipped < offset) {
                return new byte[0];
            }
            return in.readNBytes(Math.max(length, 0));
        } catch (IOException e) {
            throw new StorageException("첨부파일 구간을 읽을 수 없습니다", e);
        }
    }

    public void delete(Long memberId, Long attachmentId) {
        Attachment attachment = getAttachment(attachmentId);
        // [GoodCode][TST-03] 패키지 공개 API 로 정의된 loadVisible 을 호출
        Post post = postService.loadVisible(attachment.getPostId());
        if (!post.isWrittenBy(memberId)) {
            throw new ForbiddenException("본인 글의 첨부파일만 삭제할 수 있습니다");
        }
        // [GoodCode][CON-12] 전용 잠금 객체로 동기화
        synchronized (fileLock) {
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
        try (InputStream in = new SizeLimitedInputStream(data, max); OutputStream out = Files.newOutputStream(target)) {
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
            // [GoodCode][EXC-03] 구체적인 예외 타입(StorageException)으로 던진다
            throw new StorageException("업로드 디렉터리를 만들 수 없습니다", e);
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
        // [GoodCode][EXC-05] 실패를 로그로 남긴다
        } catch (IOException e) {
            log.debug("임시 파일 삭제 실패: {}", path, e);
        }
    }

    /** 읽은 바이트 수가 한도를 넘으면 InvalidInputException 을 던지는 입력 스트림. */
    // [GoodCode][OOP-07] 상위 클래스(FilterInputStream)와 다른 이름을 쓴다
    private static final class SizeLimitedInputStream extends FilterInputStream {

        private final long max;
        private long consumed;

        SizeLimitedInputStream(InputStream in, long max) {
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
