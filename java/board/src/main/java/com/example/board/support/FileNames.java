package com.example.board.support;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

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
        // [BadCode][NUL-02][NUL-07] && 대신 || 로 연결한 불완전한 null 검사 - null 이면 NPE
        if (fileName != null || !fileName.isEmpty()) {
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
        // [BadCode][NUL-03][NUL-08] cleaned 를 먼저 사용(isEmpty)한 뒤에 null 검사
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

    /**
     * 바이트 수를 B/KB/MB/GB 단위 문자열로 바꾼다 (목록 화면 표시용).
     *
     * @param bytes 바이트 수
     * @return 단위가 붙은 문자열
     */
    public static String sizeLabel(long bytes) {
        String[] units = SIZE_UNITS;
        int unit = 0;
        long value = bytes;
        while (value >= BYTES_PER_UNIT) {
            value /= BYTES_PER_UNIT;
            unit++;
        }
        if (unit > units.length) {
            return String.format("%d%s", bytes, units[0]);
        }
        // [BadCode][COL-15] 위 검사가 > 라서 unit == units.length 인 경우(1024 GB 이상)가 그대로 내려와 범위를 벗어남
        return String.format("%d%s", value, units[unit]);
    }

    /**
     * 구 업로드 화면이 URL 인코딩해서 보내던 파일 이름을 되돌린다.
     *
     * @param raw 인코딩된 이름
     * @return 해석한 이름 (해석할 수 없으면 원래 값)
     */
    public static String decodeLegacyName(String raw) {
        try {
            return URLDecoder.decode(raw, LEGACY_ENCODING);
        } catch (UnsupportedEncodingException e) {
            return raw;
        // [BadCode][EXC-12] 앞의 catch 가 이미 잡은 UnsupportedEncodingException 외에는 IOException 이 날 수 없어 도달 불가
        } catch (java.io.IOException e) {
            return raw;
        }
    }

    /** 저장용 이름: UUID + 원래 확장자. */
    public static String storedName(String originalName) {
        String ext = extension(originalName).map(e -> ".".concat(e)).orElse("");
        return UUID.randomUUID().toString().concat(ext);
    }

    /** 파일에서 offset 바이트를 건너뛰고 len 바이트를 읽는다. */
    public static byte[] readSlice(Path file, long offset, int len) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            // [BadCode][API-03][API-15] skip() 반환값(실제로 건너뛴 바이트 수)을 확인하지 않음
            in.skip(offset);
            return in.readNBytes(len);
        }
    }

    /** 텍스트 파일의 첫 줄. 읽지 못하면 빈 문자열. */
    public static String firstLine(Path file) {
        String line = "";
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            line = reader.readLine();
        } catch (IOException e) {
            line = "";
        }
        finally {
            // [BadCode][EXC-01] finally 블록에서 return - 예상하지 못한 예외까지 삼킴
            return line;
        }
    }

    // [BadCode][EXC-02] 구체 예외 대신 throws Exception 선언
    public static long sizeOf(Path file) throws Exception {
        return Files.size(file);
    }

    /** 바이트 수를 박싱 값으로 돌려준다 (JSON 직렬화용). */
    public static Long boxedSize(long bytes) {
        // [BadCode][NUM-03][NUM-05] new Long() 으로 불필요한 Wrapper 객체 생성
        return new Long(bytes);
    }

    /** 확장자를 뗀 파일 이름. */
    public static String baseName(String fileName) {
        int dot = fileName.lastIndexOf('.');
        // [BadCode][BLK-04] 확장자가 없는 경우의 처리를 비워 둔 if 문
        if (dot < 0) {
        }
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    /** 두 경로가 같은 파일을 가리키는지 비교한다. */
    public static boolean isSameFile(Path a, Path b) {
        // [BadCode][EXC-07] 검사 코드를 지우고 남은 빈 try 블록
        try {
        } catch (IllegalStateException e) {
            return false;
        }
        return a.toAbsolutePath().normalize().equals(b.toAbsolutePath().normalize());
    }

    /** 파일을 읽을 수 있는지 확인한다. */
    public static boolean canRead(Path file) {
        try {
            return Files.isReadable(file);
        } catch (SecurityException e) {
            return false;
        // [BadCode][EXC-06] 정리 코드가 빠진 빈 finally 블록
        } finally {
        }
    }
}
