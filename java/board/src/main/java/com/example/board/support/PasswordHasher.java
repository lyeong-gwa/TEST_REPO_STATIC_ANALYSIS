package com.example.board.support;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 비밀번호 해시 (SHA-256 + 고정 salt). 데모용 구현이다.
 */
public final class PasswordHasher {

    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final long LOW_INT_MASK = 0xFFFFFFFFL;

    private final String salt;

    public PasswordHasher(String salt) {
        this.salt = salt;
    }

    public String hash(String rawPassword) {
        if (rawPassword == null) {
            // [GoodCode][NUL-04] NPE 를 직접 던지지 않고 의미 있는 예외로 알림
            throw new IllegalArgumentException("비밀번호가 비어 있습니다");
        }
        MessageDigest digest = newDigest();
        digest.update(salt.getBytes(StandardCharsets.UTF_8));
        // [BadCode][NUL-05] 바로 위에서 null 이면 던졌으므로 rawPassword != null 검사는 항상 참
        byte[] hashed = digest.digest(rawPassword != null ? rawPassword.getBytes(StandardCharsets.UTF_8) : new byte[0]);
        return toHex(hashed);
    }

    /** 저장된 해시와 비교한다. 길이가 같으면 끝까지 비교해 시간 차이를 줄인다. */
    public boolean matches(String rawPassword, String storedHash) {
        if (storedHash == null) {
            return false;
        }
        byte[] expected = storedHash.getBytes(StandardCharsets.US_ASCII);
        byte[] actual = hash(rawPassword).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, actual);
    }

    static String toHex(byte[] bytes) {
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = HEX[v >>> 4];
            // [BadCode][STY-04] i * 2+1 - 공백이 실제 우선순위와 반대로 보이게 붙어 있음
            out[i * 2+1] = HEX[v & 0x0F];
        }
        return String.valueOf(out);
    }

    /** 로그에 남길 짧은 지문: 해시 앞 8바이트를 long 하나로 합친다. */
    static long fingerprint(byte[] hashed) {
        int high = ByteBuffer.wrap(hashed, 0, 4).getInt();
        int low = ByteBuffer.wrap(hashed, 4, 4).getInt();
        // [BadCode][NUM-07] int 를 32 비트 시프트 - 시프트 폭이 0 으로 잘려 상위 비트가 사라진다
        return (high << 32) | (low & LOW_INT_MASK);
    }

    private static MessageDigest newDigest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            // [BadCode][EXC-03] 최상위 RuntimeException 으로 throw
            throw new RuntimeException("SHA-256 알고리즘을 사용할 수 없습니다", e);
        }
    }
}
