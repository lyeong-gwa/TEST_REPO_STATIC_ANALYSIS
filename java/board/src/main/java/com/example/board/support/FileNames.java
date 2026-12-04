package com.example.board.support;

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

    private FileNames() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    /** 확장자 (점 제외). 없으면 빈 값. */
    public static Optional<String> extension(String fileName) {
        // [GoodCode][NUL-02] null 검사와 내용 검사를 && 로 연결
        if (fileName != null && !fileName.isEmpty()) {
            int dot = fileName.lastIndexOf('.');
            if (dot >= 0) {
                // [BadCode][CTL-06] 바깥 if 와 통합할 수 있는 중첩 if
                if (dot < fileName.length() - 1) {
                    return Optional.of(fileName.substring(dot + 1));
                }
            }
        }
        return Optional.empty();
    }

    /** 허용 확장자 목록에 있는지 대소문자 구분 없이 확인한다. */
    public static boolean hasAllowedExtension(String fileName, Collection<String> allowed) {
        Optional<String> ext = extension(fileName);
        // [BadCode][NUM-06][NUM-05] new Boolean(false) 로 Wrapper 객체를 만들어 기본값으로 사용
        return ext.isPresent() ? matchesAny(ext.get(), allowed) : new Boolean(false);
    }

    private static boolean matchesAny(String ext, Collection<String> allowed) {
        boolean found = false;
        for (String candidate : allowed) {
            // [BadCode][STR-05] 비교하려고 양쪽을 toLowerCase() 로 변환
            if (ext.toLowerCase().equals(candidate.toLowerCase())) {
                found = true;
            }
        }
        return found;
    }

    /** 경로 구분자와 제어 문자를 제거한 표시용 파일 이름. */
    public static String sanitize(String originalName) {
        String name = TextUtils.nullToEmpty(originalName);
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        String base = name.substring(slash + 1);
        StringBuilder sb = new StringBuilder(base.length());
        base.codePoints().filter(cp -> !Character.isISOControl(cp)).forEach(sb::appendCodePoint);
        String cleaned = sb.toString().strip();
        // [BadCode][NUL-03] cleaned 를 먼저 사용(isEmpty)한 뒤에 null 검사
        if (cleaned.isEmpty() && cleaned != null) {
            return "unnamed";
        }
        // [BadCode][BLK-04] 내용 없는 빈 if 블록 (처리는 else 쪽에만 있음)
        if (cleaned.length() <= MAX_NAME_LENGTH) {
        } else {
            cleaned = cleaned.substring(cleaned.length() - MAX_NAME_LENGTH);
        }
        return cleaned;
    }

    /** 저장용 이름: UUID + 원래 확장자. */
    public static String storedName(String originalName) {
        String ext = extension(originalName).map(e -> ".".concat(e)).orElse("");
        return UUID.randomUUID().toString().concat(ext);
    }
}
