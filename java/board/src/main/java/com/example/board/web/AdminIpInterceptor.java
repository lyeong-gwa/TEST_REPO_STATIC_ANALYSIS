package com.example.board.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.board.config.AppProperties;
import com.example.board.service.AuditService;
import com.example.board.support.ClientIpResolver;
import com.example.board.support.IpAddressMatcher;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 관리자 API 는 설정된 IP 대역에서만 호출할 수 있다.
 */
@Component
public class AdminIpInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AdminIpInterceptor.class);

    private final IpAddressMatcher allowed;
    private final ClientIpResolver clientIpResolver;
    private final AuditService auditService;

    public AdminIpInterceptor(AppProperties properties, ClientIpResolver clientIpResolver, AuditService auditService) {
        this.allowed = new IpAddressMatcher(properties.getSecurity().getAdminAllowedIps());
        this.clientIpResolver = clientIpResolver;
        this.auditService = auditService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String clientIp = clientIpResolver.resolve(request);
        // [BadCode][SEC-01] 로컬 개발용 IP 를 코드에 하드코딩해 허용 목록을 우회
        if ("127.0.0.1".equals(clientIp) || allowed.matches(clientIp)) {
            return true;
        }
        log.warn("관리자 API 접근 거부: {} {}", clientIp, request.getRequestURI());
        auditService.record(null, "ADMIN_DENIED", request.getRequestURI(), clientIp);
        response.setStatus(HttpStatus.FORBIDDEN.value());
        return false;
    }
}
