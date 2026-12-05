package com.example.board.support;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/**
 * 업로드 파일 이름 처리.
 */
public final class FileNames {

    private static final int MAX_NAME_LENGTH = 100;
    private static final String[] SIZE_UNITS = {"B", "KB", "MB", "GB"};
    private static final long BYTES_PER_UNIT = 1024;
    private static final String LEGACY_ENCODING = "UTF-8";

    private FileNames() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    /** 확장자 (점 제외). 없으면 빈 값. */
    public static Optional<String> extension(String fileName) {
        // [GoodCode][NUL-02][NUL-07] null 검사와 내용 검사를 && 로 연결
        if (fileName != null && !fileName.isEmpty()) {
            int dot = fileName.lastIndexOf('.');
            // [GoodCode][CTL-06] 두 조건을 하나의 if 로 통합
            if (dot >= 0 && dot < fileName.length() - 1) {
                return Optional.of(fileName.substring(dot + 1));
            }
        }
        return Optional.empty();
    }

    /** 허용 확장자 목록에 있는지 대소문자 구분 없이 확인한다. */
    public static boolean hasAllowedExtension(String fileName, Collection<String> allowed) {
        // [GoodCode][STR-05] 대소문자 변환 없이 CASE_INSENSITIVE_ORDER 집합으로 비교
        Set<String> allowedSet = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        allowedSet.addAll(allowed);
        // [GoodCode][NUM-06][NUM-05] Boolean 래퍼 없이 원시 boolean 결과(isPresent)를 그대로 반환
        return extension(fileName).filter(allowedSet::contains).isPresent();
    }

    /** 경로 구분자와 제어 문자를 제거한 표시용 파일 이름. */
    public static String sanitize(String originalName) {
        String name = TextUtils.nullToEmpty(originalName);
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        String base = name.substring(slash + 1);
        StringBuilder sb = new StringBuilder(base.length());
        base.codePoints().filter(cp -> !Character.isISOControl(cp)).forEach(sb::appendCodePoint);
        String cleaned = sb.toString().strip();
        // [GoodCode][NUL-03][NUL-08] strip() 결과는 null 이 아니므로 뒤늦은 null 검사를 두지 않음
        if (cleaned.isEmpty()) {
            return "unnamed";
        }
        // [GoodCode][BLK-04] 처리할 분기만 남긴 if
        if (cleaned.length() > MAX_NAME_LENGTH) {
            return cleaned.substring(cleaned.length() - MAX_NAME_LENGTH);
        }
        return cleaned;
    }

    /** 저장용 이름: UUID + 원래 확장자. */
    public static String storedName(String originalName) {
        String ext = extension(originalName).map(e -> ".".concat(e)).orElse("");
        return UUID.randomUUID().toString().concat(ext);
    }
}
