package com.example.board.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("TextUtils")
class TextUtilsTest {

    private String summary(String text, int maxLength) {
        return TextUtils.summarize(text, maxLength);
    }

    private List<String> tags(String raw) {
        return TextUtils.splitTags(raw);
    }

    @Nested
    @DisplayName("요약")
    // [GoodCode][TST-01] @Nested 를 붙여 내부 테스트 클래스가 실행되게 함
    class Summarize {

        @Test
        void keepsShortText() {
            assertThat(summary("짧은 글", 10)).isEqualTo("짧은 글");
        }

        @Test
        void cutsLongTextWithEllipsis() {
            assertThat(summary("가나다라마바사", 3)).isEqualTo("가나다...");
        }

        @Test
        void flattensLineBreaks() {
            assertThat(summary("첫 줄\n둘째 줄", 20)).isEqualTo("첫 줄 둘째 줄");
        }
    }

    @DisplayName("태그")
    // [BadCode][TST-01] @Nested 가 빠진 JUnit 5 내부 테스트 클래스 (테스트가 실행되지 않음)
    class Tags {

        @Test
        void splitsAndCleansTags() {
            assertThat(tags(" java, spring ,,java ")).containsExactly("java", "spring");
        }

        @Test
        void emptyInputGivesEmptyList() {
            assertThat(tags("  ")).isEmpty();
        }

        @Test
        void joinsTags() {
            assertThat(TextUtils.joinTags(List.of("a", "b"))).isEqualTo("a,b");
        }
    }

    @Test
    void escapesLikeWildcards() {
        assertThat(TextUtils.toLikePattern("50%_off")).isEqualTo("%50\\%\\_off%");
    }

    @Test
    void masksEmail() {
        assertThat(TextUtils.maskEmail("chulsoo@example.com")).isEqualTo("ch*****@example.com");
    }

    @Test
    void blankDetection() {
        assertThat(TextUtils.isBlank(null)).isTrue();
        assertThat(TextUtils.isBlank(" \t")).isTrue();
        assertThat(TextUtils.hasText("x")).isTrue();
    }
}
