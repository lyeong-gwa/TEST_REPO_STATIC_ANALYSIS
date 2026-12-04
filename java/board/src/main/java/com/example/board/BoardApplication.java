package com.example.board;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 게시판 서비스 진입점.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class BoardApplication {

    public static void main(String[] args) {
        SpringApplication.run(BoardApplication.class, args);
        // [BadCode][API-01] 기동 완료 메시지를 System.out 으로 출력
        System.out.println("게시판 서비스가 시작되었습니다.");
    }
}
