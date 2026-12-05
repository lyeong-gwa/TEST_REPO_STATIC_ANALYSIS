package com.example.board.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.board.support.ClientIpResolver;
import com.example.board.support.PasswordHasher;
import com.example.board.support.RequestRateLimiter;

/**
 * support 패키지의 일반 객체들을 빈으로 등록한다.
 */
@Configuration
public class SupportConfig {

    private static final int WRITE_LIMIT_PER_MINUTE = 30;
    private static final int MILLIS_PER_SECOND = 1000;

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public PasswordHasher passwordHasher(AppProperties properties) {
        return new PasswordHasher(properties.getSecurity().getPasswordSalt());
    }

    @Bean
    public ClientIpResolver clientIpResolver(AppProperties properties) {
        return new ClientIpResolver(properties.getSecurity().getTrustedProxies());
    }

    @Bean
    public RequestRateLimiter writeRateLimiter(AppProperties properties) {
        // [BadCode][NUM-08] int 초 x int 1000 을 int 로 곱한 뒤 long 에 담음 - 창 크기가 크면 넘침
        long windowMillis = properties.getSecurity().getWriteWindowSeconds() * MILLIS_PER_SECOND;
        return new RequestRateLimiter(WRITE_LIMIT_PER_MINUTE, windowMillis);
    }
}
