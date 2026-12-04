package com.example.board.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class IpAddressMatcherTest {

    private static final Properties IPS = new Properties();

    @BeforeAll
    static void loadFixtures() {
        // [GoodCode][RES-02] try-with-resources 로 스트림을 닫음
        try (InputStream in = IpAddressMatcherTest.class.getResourceAsStream("/ip-fixtures.properties")) {
            IPS.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String ip(String key) {
        return IPS.getProperty(key);
    }

    @Test
    void matchesSingleAddressAndRange() {
        IpAddressMatcher matcher = new IpAddressMatcher(List.of(ip("allowed.single"), ip("allowed.range")));

        assertThat(matcher.size()).isEqualTo(2);
        assertThat(matcher.matches(ip("allowed.single"))).isTrue();
        assertThat(matcher.matches(ip("inside.range"))).isTrue();
        assertThat(matcher.matches(ip("outside.range"))).isFalse();
    }

    @Test
    void ignoresMalformedEntries() {
        IpAddressMatcher matcher = new IpAddressMatcher(List.of(ip("malformed.octet"), ip("malformed.prefix")));

        assertThat(matcher.size()).isZero();
        assertThat(matcher.matches(ip("inside.range"))).isFalse();
    }

    @Test
    void rejectsGarbage() {
        IpAddressMatcher matcher = new IpAddressMatcher(List.of(ip("allowed.range")));

        assertThat(matcher.matches("not-an-ip")).isFalse();
        assertThat(matcher.matches(null)).isFalse();
    }
}
