package com.example.board.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.example.board.web.AdminIpInterceptor;

/**
 * MVC 설정: 관리자 API 에 IP 접근 제어 인터셉터를 건다.
 */
@Configuration
// [BadCode][OOP-01] 상수를 쓰려고 Constants 인터페이스를 구현
public class WebConfig implements WebMvcConfigurer, BoardDefaults {

    private final AdminIpInterceptor adminIpInterceptor;

    public WebConfig(AdminIpInterceptor adminIpInterceptor) {
        this.adminIpInterceptor = adminIpInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminIpInterceptor).addPathPatterns(ADMIN_PATH_PATTERN);
    }

    // [BadCode][BLK-01] 주석 없는 빈 오버라이드 메서드 (선언은 @Override 줄에서 시작)
    @Override
    public void addFormatters(FormatterRegistry registry) {
    }
}
