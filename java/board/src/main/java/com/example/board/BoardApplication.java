package com.example.board;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(BoardApplication.class);

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(BoardApplication.class, args);
        // [GoodCode][API-16] 종료 처리는 표준 API(Spring 종료 훅)에 맡긴다
        context.registerShutdownHook();
        // [GoodCode][API-01] 기동 완료 메시지는 로거로 남긴다
        log.info("게시판 서비스가 시작되었습니다.");
    }
}
