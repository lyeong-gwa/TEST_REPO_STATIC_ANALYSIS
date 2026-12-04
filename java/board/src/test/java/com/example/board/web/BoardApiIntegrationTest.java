package com.example.board.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.example.board.config.BoardDefaults;
import com.fasterxml.jackson.databind.JsonNode;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "board.upload.directory=target/test-uploads")
class BoardApiIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    private static HttpHeaders asMember(long memberId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(BoardDefaults.MEMBER_ID_HEADER, String.valueOf(memberId));
        return headers;
    }

    // [BadCode][EXC-02] 구체적인 예외 대신 throws Exception 선언 (선언은 여기 @Test 부터 시작)
    @Test
    void listsCategoriesAndPosts() throws Exception {
        ResponseEntity<JsonNode> categories = rest.getForEntity("/api/categories", JsonNode.class);
        assertThat(categories.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(categories.getBody()).hasSizeGreaterThanOrEqualTo(3);

        ResponseEntity<JsonNode> page = rest.getForEntity("/api/posts?categoryId=2&page=1&size=10", JsonNode.class);
        assertThat(page.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(page.getBody().get("totalCount").asInt()).isGreaterThanOrEqualTo(2);
        assertThat(page.getBody().get("pageNumbers").get(0).asInt()).isEqualTo(1);
    }

    @Test
    void joinWriteCommentAndSearch() {
        Map<String, String> join = Map.of("loginId", "tester01", "password", "password123",
                "nickname", "테스터", "email", "tester@example.com");
        ResponseEntity<JsonNode> joined = rest.postForEntity("/api/members", join, JsonNode.class);
        assertThat(joined.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        long memberId = joined.getBody().get("id").asLong();
        assertThat(joined.getBody().get("email").asText()).isEqualTo("te****@example.com");

        Map<String, Object> post = Map.of("categoryId", 2, "title", "통합 테스트 글",
                "content", "검색어 고양이 가 들어 있는 본문", "tags", "test,고양이");
        ResponseEntity<JsonNode> created = rest.exchange("/api/posts", HttpMethod.POST,
                new HttpEntity<>(post, asMember(memberId)), JsonNode.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        long postId = created.getBody().get("id").asLong();

        ResponseEntity<JsonNode> comment = rest.exchange(
                String.format("/api/posts/%d/comments", postId), HttpMethod.POST,
                new HttpEntity<>(Map.of("content", "첫 댓글"), asMember(3L)), JsonNode.class);
        assertThat(comment.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<JsonNode> inbox = rest.exchange(String.format("/api/members/%d/notifications", memberId),
                HttpMethod.GET, new HttpEntity<>(asMember(memberId)), JsonNode.class);
        assertThat(inbox.getBody()).hasSize(1);

        ResponseEntity<JsonNode> found = rest.getForEntity("/api/search?q=고양이", JsonNode.class);
        assertThat(found.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(found.getBody().get(0).get("snippet").asText()).contains("<mark>고양이</mark>");
    }

    @Test
    void rejectsInvalidInput() {
        ResponseEntity<JsonNode> missingHeader = rest.postForEntity("/api/posts",
                Map.of("categoryId", 2, "title", "t", "content", "c"), JsonNode.class);
        assertThat(missingHeader.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        ResponseEntity<JsonNode> notFound = rest.getForEntity("/api/posts/9999", JsonNode.class);
        assertThat(notFound.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(notFound.getBody().get("code").asText()).isEqualTo("B404");

        ResponseEntity<JsonNode> shortKeyword = rest.getForEntity("/api/search?q=a", JsonNode.class);
        assertThat(shortKeyword.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void adminEndpointsWorkFromAllowedAddress() {
        ResponseEntity<JsonNode> stats = rest.getForEntity("/api/admin/stats", JsonNode.class);
        assertThat(stats.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(stats.getBody().get("totalViews").asLong()).isGreaterThan(0L);

        ResponseEntity<String> monthly = rest.getForEntity("/api/admin/reports/monthly?month=2026-11", String.class);
        assertThat(monthly.getBody()).contains("2026-11 월간 리포트");

        ResponseEntity<String> csv = rest.getForEntity("/api/admin/reports/posts.csv?categoryId=2", String.class);
        assertThat(csv.getBody()).startsWith("id,title,author_id");
    }
}
