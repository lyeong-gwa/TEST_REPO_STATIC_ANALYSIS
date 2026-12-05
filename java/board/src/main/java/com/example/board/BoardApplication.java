package com.example.board;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 게시판 서비스 진입점.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class BoardApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(BoardApplication.class, args);
        // [BadCode][API-16] JDK 내부 API sun.misc.Signal 로 종료 신호를 직접 처리
        sun.misc.Signal.handle(new sun.misc.Signal("TERM"), sig -> context.close());
        // [BadCode][API-01] 기동 완료 메시지를 System.out 으로 출력
        System.out.println("게시판 서비스가 시작되었습니다.");
    }
}
