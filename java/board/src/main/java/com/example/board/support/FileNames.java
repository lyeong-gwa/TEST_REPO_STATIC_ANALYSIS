package com.example.board.support;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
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
        if (unit >= units.length) {
            return String.format("%d%s", bytes, units[0]);
        }
        // [GoodCode][COL-15] 위 검사를 >= 로 해서 unit 은 항상 배열 범위 안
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
        // [GoodCode][EXC-12] 실제로 던져지는 UnsupportedEncodingException 만 잡는다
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
            // [GoodCode][API-03][API-15] skipNBytes 로 요청한 만큼 반드시 건너뜀
            in.skipNBytes(offset);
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
        // [GoodCode][EXC-01] finally 밖에서 결과를 반환한다
        return line;
    }

    // [GoodCode][EXC-02] 실제로 던지는 IOException 만 선언
    public static long sizeOf(Path file) throws IOException {
        return Files.size(file);
    }

    /** 바이트 수를 박싱 값으로 돌려준다 (JSON 직렬화용). */
    public static Long boxedSize(long bytes) {
        // [GoodCode][NUM-03][NUM-05] Long.valueOf 사용
        return Long.valueOf(bytes);
    }

    /** 확장자를 뗀 파일 이름. */
    public static String baseName(String fileName) {
        int dot = fileName.lastIndexOf('.');
        // [GoodCode][BLK-04] 비어 있던 if 문 제거
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    /** 두 경로가 같은 파일을 가리키는지 비교한다. */
    public static boolean isSameFile(Path a, Path b) {
        // [GoodCode][EXC-07] 빈 try 블록 없이 바로 비교한다
        return a.toAbsolutePath().normalize().equals(b.toAbsolutePath().normalize());
    }

    /** 파일을 읽을 수 있는지 확인한다. */
    public static boolean canRead(Path file) {
        try {
            return Files.isReadable(file);
        } catch (SecurityException e) {
            return false;
        // [GoodCode][EXC-06] 빈 finally 블록 제거
        }
    }
}
