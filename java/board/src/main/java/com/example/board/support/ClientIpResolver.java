package com.example.board.support;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 요청자 IP 판별. 신뢰하는 프록시를 거친 요청이면 X-Forwarded-For 의 첫 번째 값을 쓴다.
 */
public class ClientIpResolver {

    private static final String FORWARDED_HEADER = "X-Forwarded-For";
    private static final String UNKNOWN_CLIENT = "unknown";

    private final IpAddressMatcher trustedProxies;

    public ClientIpResolver(List<String> trustedProxyRanges) {
        this.trustedProxies = new IpAddressMatcher(trustedProxyRanges);
    }

    public String resolve(HttpServletRequest request) {
        String remote = request.getRemoteAddr();
        if (remote == null) {
            // [GoodCode][SEC-01] IP 리터럴 대신 의미 있는 상수를 돌려준다
            return UNKNOWN_CLIENT;
        }
        String forwarded = request.getHeader(FORWARDED_HEADER);
        if (TextUtils.isBlank(forwarded) || !trustedProxies.matches(remote)) {
            return remote;
        }
        int comma = forwarded.indexOf(',');
        String first = comma < 0 ? forwarded : forwarded.substring(0, comma);
        return first.strip();
    }
}
