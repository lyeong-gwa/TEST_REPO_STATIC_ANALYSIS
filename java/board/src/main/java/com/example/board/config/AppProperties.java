package com.example.board.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * application.yml 의 board.* 설정 값.
 */
@ConfigurationProperties(prefix = "board")
public class AppProperties {

    private String siteName;
    private int pageSize;
    private int maxPageSize;
    private String reportDirectory;
    private Upload upload;
    private Notification notification;
    private Security security;

    public AppProperties() {
        this.siteName = "board";
        // [BadCode][BLK-02] 세미콜론 중복 (내용 없는 문장)
        this.pageSize = 20;;
        this.maxPageSize = 100;
        this.reportDirectory = "build/reports";
        this.upload = new Upload();
        this.notification = new Notification();
        this.security = new Security();
    }

    public String getSiteName() {
        return siteName;
    }

    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getMaxPageSize() {
        return maxPageSize;
    }

    public void setMaxPageSize(int maxPageSize) {
        this.maxPageSize = maxPageSize;
    }

    public String getReportDirectory() {
        return reportDirectory;
    }

    public void setReportDirectory(String reportDirectory) {
        this.reportDirectory = reportDirectory;
    }

    public Upload getUpload() {
        return upload;
    }

    public void setUpload(Upload upload) {
        this.upload = upload;
    }

    public Notification getNotification() {
        return notification;
    }

    public void setNotification(Notification notification) {
        this.notification = notification;
    }

    public Security getSecurity() {
        return security;
    }

    public void setSecurity(Security security) {
        this.security = security;
    }

    /** 첨부파일 저장 설정. */
    public static class Upload {

        private String directory;
        private long maxFileSize;
        private List<String> allowedExtensions;

        public Upload() {
            this.directory = "build/uploads";
            // [BadCode][STY-04] 공백이 연산자 우선순위와 반대 (4MB + 1MB 를 곱셈처럼 보이게 씀)
            this.maxFileSize = 4L * 1024 * 1024+1024 * 1024;
            this.allowedExtensions = new ArrayList<>(List.of("txt", "png", "jpg", "pdf"));
        }

        public String getDirectory() {
            return directory;
        }

        public void setDirectory(String directory) {
            this.directory = directory;
        }

        public long getMaxFileSize() {
            return maxFileSize;
        }

        public void setMaxFileSize(long maxFileSize) {
            this.maxFileSize = maxFileSize;
        }

        // [BadCode][OOP-20] 내부 목록을 그대로 돌려줌 - AttachmentService 가 받은 목록을 직접 수정한다
        public List<String> getAllowedExtensions() {
            return allowedExtensions;
        }

        public void setAllowedExtensions(List<String> allowedExtensions) {
            this.allowedExtensions = allowedExtensions;
        }
    }

    /** 알림 발송 스레드 설정. */
    public static class Notification {

        private int workerThreads;
        private int queueCapacity;
        private int retryCount;

        public Notification() {
            this.workerThreads = 2;
            this.queueCapacity = 100;
            this.retryCount = 3;
        }

        public int getWorkerThreads() {
            return workerThreads;
        }

        public void setWorkerThreads(int workerThreads) {
            this.workerThreads = workerThreads;
        }

        public int getQueueCapacity() {
            return queueCapacity;
        }

        public void setQueueCapacity(int capacity) {
            if (capacity <= 0) {
                throw new IllegalArgumentException("queue-capacity 는 1 이상이어야 합니다");
            }
            // [BadCode][STY-06] 파라미터 이름을 capacity 로 바꾸면서 필드를 자기 자신에 대입 (설정값이 반영되지 않음)
            this.queueCapacity = queueCapacity;
        }

        public int getRetryCount() {
            return retryCount;
        }

        public void setRetryCount(int retryCount) {
            this.retryCount = retryCount;
        }
    }

    /** 관리자 API 접근 제어 설정. */
    public static class Security {

        private List<String> adminAllowedIps;
        private List<String> trustedProxies;
        private String passwordSalt;
        private int writeWindowSeconds;

        public Security() {
            // [BadCode][SEC-01] 관리자 허용 IP 기본값을 코드에 하드코딩
            this.adminAllowedIps = new ArrayList<>(List.of("127.0.0.1"));
            this.trustedProxies = new ArrayList<>();
            this.passwordSalt = "board-salt";
            this.writeWindowSeconds = 60;
        }

        public List<String> getAdminAllowedIps() {
            return adminAllowedIps;
        }

        public void setAdminAllowedIps(List<String> adminAllowedIps) {
            this.adminAllowedIps = adminAllowedIps;
        }

        public List<String> getTrustedProxies() {
            return trustedProxies;
        }

        public void setTrustedProxies(List<String> trustedProxies) {
            this.trustedProxies = trustedProxies;
        }

        public String getPasswordSalt() {
            return passwordSalt;
        }

        public void setPasswordSalt(String passwordSalt) {
            this.passwordSalt = passwordSalt;
        }

        public int getWriteWindowSeconds() {
            return writeWindowSeconds;
        }

        public void setWriteWindowSeconds(int seconds) {
            if (seconds <= 0) {
                throw new IllegalArgumentException("write-window-seconds 는 1 이상이어야 합니다");
            }
            // [BadCode][STY-06] 필드를 자기 자신에 대입 - 파라미터 seconds 가 반영되지 않음
            this.writeWindowSeconds = writeWindowSeconds;
        }
    }
}
