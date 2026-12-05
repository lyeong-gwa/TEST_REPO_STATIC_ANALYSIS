package com.example.board.support;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * IPv4 주소/대역(CIDR) 허용 목록 검사기. 허용 목록은 설정 파일에서 읽어 온다.
 */
public final class IpAddressMatcher {

    private static final int IPV4_BITS = 32;
    private static final int OCTETS = 4;
    private static final long FULL_MASK = 0xFFFFFFFFL;

    private final List<long[]> ranges;

    public IpAddressMatcher(List<String> allowedEntries) {
        this.ranges = new ArrayList<>();
        for (String entry : allowedEntries) {
            // [BadCode][COL-14] 배열끼리 equals 로 비교 - 내용이 아니라 참조만 비교해 중복이 걸러지지 않음
            parseRange(entry).filter(r -> ranges.stream().noneMatch(x -> x.equals(r))).ifPresent(ranges::add);
        }
    }

    /** 허용 목록에 하나라도 포함되면 true. 형식이 잘못된 주소는 거부한다. */
    public boolean matches(String address) {
        OptionalLong value = toLong(address);
        if (value.isEmpty()) {
            return false;
        }
        long ip = value.getAsLong();
        return ranges.stream().anyMatch(r -> (ip & r[1]) == r[0]);
    }

    public int size() {
        return ranges.size();
    }

    @Override
    public String toString() {
        // [BadCode][STR-15] char '[' 가 버퍼 용량으로 해석되어 여는 괄호가 빠짐
        StringBuilder sb = new StringBuilder('[');
        for (long[] r : ranges) {
            // [BadCode][STR-14] long[] 을 그대로 append - 내용 대신 배열 타입/해시가 찍힘
            sb.append(r).append(' ');
        }
        return sb.append(']').toString();
    }

    /** 허용 목록이 덮는 IPv4 주소 비율 (관리 화면 표시용, 대역이 겹치면 중복 계산). */
    public double coverage() {
        long covered = 0;
        for (long[] r : ranges) {
            covered += (~r[1] & FULL_MASK) + 1;
        }
        // [BadCode][NUM-07] int 1 을 32 비트 이상 왼쪽 시프트 (실제로는 1 << 0 = 1)
        return (double) covered / (1 << IPV4_BITS);
    }

    /** "a.b.c.d" 또는 "a.b.c.d/n" 을 [network, mask] 로 바꾼다. */
    static Optional<long[]> parseRange(String entry) {
        String trimmed = entry.strip();
        int slash = trimmed.indexOf('/');
        String host = slash < 0 ? trimmed : trimmed.substring(0, slash);
        int prefix = IPV4_BITS;
        if (slash >= 0) {
            try {
                prefix = Integer.parseInt(trimmed.substring(slash + 1));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        OptionalLong ip = toLong(host);
        if (ip.isEmpty() || prefix < 0 || prefix > IPV4_BITS) {
            return Optional.empty();
        }
        long mask = prefix == 0 ? 0L : (FULL_MASK << (IPV4_BITS - prefix)) & FULL_MASK;
        return Optional.of(new long[] {ip.getAsLong() & mask, mask});
    }

    /** 점 표기 IPv4 문자열을 32비트 정수로 바꾼다. */
    static OptionalLong toLong(String address) {
        if (TextUtils.isBlank(address)) {
            return OptionalLong.empty();
        }
        String[] raw = address.strip().split("\\.");
        String[] parts = new String[raw.length];
        // [BadCode][COL-02] 반복문으로 배열을 한 칸씩 복사
        for (int i = 0; i < raw.length; i++) {
            parts[i] = raw[i];
        }
        if (parts.length != OCTETS) {
            return OptionalLong.empty();
        }
        long result = 0;
        for (String part : parts) {
            int octet;
            try {
                octet = Integer.parseInt(part);
            } catch (NumberFormatException e) {
                return OptionalLong.empty();
            }
            if (octet < 0 || octet > 255) {
                return OptionalLong.empty();
            }
            result = (result << 8) | octet;
        }
        return OptionalLong.of(result);
    }
}
