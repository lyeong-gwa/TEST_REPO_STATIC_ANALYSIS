# BadCode / GoodCode 코드 브랜치

개인 code smell 학습용 게시판 서비스(Spring Boot 3, Java 17, Maven, H2)입니다.

- **BadCode 브랜치**: 일부러 code smell 을 넣은 코드. smell 이 있는 줄 바로 위에 `// [BadCode][분류코드] 설명` 주석이 있습니다.
- **GoodCode 브랜치**: BadCode 에서 갈라져 나와 smell 을 하나씩 고친 코드. 고친 자리에 `// [GoodCode][분류코드] 설명` 주석이 있고, 개선 1건이 커밋 1개입니다.

분류코드 설명, 개선 커밋 목록, 학습 노트는 `main` 브랜치의 `Docs/` 에 있습니다.

```
cd java/board
mvn test               # 테스트
mvn spring-boot:run    # http://localhost:8080
```
