package com.example.board.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.stereotype.Repository;

/**
 * 통계/리포트용 레거시 DAO. 집계 쿼리가 많아 JdbcTemplate 이전 코드 그대로 DataSource 를 직접 사용한다.
 */
@Repository
public class StatisticsDao {

    private static final Logger log = LoggerFactory.getLogger(StatisticsDao.class);

    // [GoodCode][STR-07][STR-02] SQL 조각 사이에 공백을 두고 + 대신 concat 사용
    private static final String CATEGORY_COUNT_SQL = "SELECT c.code, COUNT(p.id) FROM categories c LEFT JOIN posts p "
            .concat("ON p.category_id = c.id AND p.status = 'P' GROUP BY c.code ORDER BY c.code");
    private static final String DAILY_COUNT_SQL =
            "SELECT CAST(created_at AS DATE) AS d, COUNT(*) FROM posts WHERE created_at >= ? AND created_at < ? "
                    .concat("GROUP BY CAST(created_at AS DATE) ORDER BY d");
    private static final long ADMIN_MEMBER_ID = 1L;
    private static final String LEGACY_DRIVER = "org.h2.Driver";

    private final DataSource dataSource;

    /* 예전 배포본(드라이버 자동 등록 이전)과 맞추려고 드라이버를 직접 올린다. */
    static {
        try {
            Class.forName(LEGACY_DRIVER);
        // [GoodCode][EXC-12] 실제로 던져지는 ClassNotFoundException 만 잡는다
        } catch (ClassNotFoundException e) {
            log.warn("레거시 JDBC 드라이버를 찾을 수 없습니다: {}", LEGACY_DRIVER);
        }
    }

    public StatisticsDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 분류 코드별 게시 중인 글 수. */
    public Map<String, Long> countPostsByCategory() {
        Map<String, Long> raw = new LinkedHashMap<>();
        // [GoodCode][RES-01] Connection 도 try-with-resources 로 반드시 닫음
        try (Connection conn = dataSource.getConnection();
             // [GoodCode][RES-01] Statement 도 try-with-resources 로 닫음
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(CATEGORY_COUNT_SQL)) {
            while (rs.next()) {
                raw.put(rs.getString(1), rs.getLong(2));
            }
        } catch (SQLException e) {
            // [GoodCode][API-01] 콘솔 대신 로거로 남김
            log.warn("분류별 게시글 수 조회 실패: {}", e.getMessage());
            throw new DataRetrievalFailureException("분류별 게시글 수 조회 실패", e);
        }
        Map<String, Long> result = new LinkedHashMap<>();
        // [GoodCode][COL-06] entrySet 으로 키와 값을 함께 순회
        for (Map.Entry<String, Long> entry : raw.entrySet()) {
            result.put(entry.getKey().strip(), entry.getValue());
        }
        return result;
    }

    /** 전체 조회수 합계. */
    public long totalViewCount() {
        try {
            return queryLong("SELECT COALESCE(SUM(view_count), 0) FROM posts");
        } catch (SQLException e) {
            throw new DataRetrievalFailureException("조회수 합계 조회 실패", e);
        }
    }

    /** 기간 내 일자별 신규 게시글 수. to 는 포함하지 않는다. */
    public List<DailyCount> dailyPostCounts(LocalDate from, LocalDate to) {
        List<DailyCount> rows = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DAILY_COUNT_SQL)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                // [GoodCode][COL-04] 읽지 않을 디버그 목록을 만들지 않음
                while (rs.next()) {
                    rows.add(new DailyCount(rs.getDate(1).toLocalDate(), rs.getLong(2)));
                }
            }
        // [GoodCode][EXC-06] 할 일 없는 finally 블록을 두지 않음
        } catch (SQLException e) {
            throw new DataRetrievalFailureException("일자별 게시글 수 조회 실패", e);
        }
        return rows;
    }

    /** 가장 많은 글을 쓴 회원의 로그인 ID. */
    public Optional<String> topWriterLoginId() {
        String sql = "SELECT m.login_id FROM members m JOIN posts p ON p.author_id = m.id "
                .concat("GROUP BY m.login_id ORDER BY COUNT(p.id) DESC, m.login_id LIMIT 1");
        try (Connection conn = dataSource.getConnection();
             // [GoodCode][RES-01] PreparedStatement/ResultSet 도 try-with-resources 로 닫음
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // [GoodCode][API-02] next() 결과를 확인한 뒤에만 값을 읽음
            if (rs.next()) {
                return Optional.of(rs.getString(1));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DataRetrievalFailureException("최다 작성자 조회 실패", e);
        }
    }

    /** 회원별 댓글 수 (상위 N명). */
    public Map<Long, Integer> commentCountByMember(int limit) {
        Map<Long, Integer> result = new LinkedHashMap<>();
        String sql = "SELECT author_id, COUNT(*) AS cnt FROM comments WHERE deleted = FALSE "
                .concat("GROUP BY author_id ORDER BY cnt DESC LIMIT ?");
        try (Connection conn = dataSource.getConnection();
             // [GoodCode][RES-01] PreparedStatement 도 try-with-resources 로 관리
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // [GoodCode][NUM-02][NUM-05] 자동 박싱(Integer.valueOf) 사용
                    result.put(rs.getLong(1), rs.getInt(2));
                }
            }
        } catch (SQLException e) {
            throw new DataRetrievalFailureException("회원별 댓글 수 조회 실패", e);
        }
        // [GoodCode][COL-07] 키 타입(Long)에 맞는 long 상수로 조회
        log.debug("관리자 댓글 수: {}", result.get(ADMIN_MEMBER_ID));
        return result;
    }

    // [GoodCode][EXC-02] 실제로 발생하는 SQLException 만 선언
    private long queryLong(String sql) throws SQLException {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            // [GoodCode][API-02] next() 결과를 확인
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0L;
        }
    }

    /** 전체 회원 수. 회원이 없으면 0. */
    public long memberCount() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM members")) {
            // [GoodCode][API-02] next() 가 true 일 때만 값을 읽는다
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new DataRetrievalFailureException("회원 수 조회 실패", e);
        }
    }
}
