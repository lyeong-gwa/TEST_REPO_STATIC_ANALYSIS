package com.example.board.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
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

    // [BadCode][STR-07][STR-02] 'P' 와 GROUP 사이 공백 누락 ("...'P'GROUP BY ..."), 문자열을 + 로 연결
    private static final String CATEGORY_COUNT_SQL = "SELECT c.code, COUNT(p.id) FROM categories c LEFT JOIN posts p ON p.category_id = c.id AND p.status = 'P'" + "GROUP BY c.code ORDER BY c.code";
    private static final String DAILY_COUNT_SQL =
            "SELECT CAST(created_at AS DATE) AS d, COUNT(*) FROM posts WHERE created_at >= ? AND created_at < ? "
                    .concat("GROUP BY CAST(created_at AS DATE) ORDER BY d");
    private static final int ADMIN_MEMBER_ID = 1;
    private static final String LEGACY_DRIVER = "org.h2.Driver";

    private final DataSource dataSource;

    /* 예전 배포본(드라이버 자동 등록 이전)과 맞추려고 드라이버를 직접 올린다. */
    static {
        try {
            Class.forName(LEGACY_DRIVER);
        } catch (ClassNotFoundException e) {
            log.warn("레거시 JDBC 드라이버를 찾을 수 없습니다: {}", LEGACY_DRIVER);
        // [BadCode][EXC-12] 앞의 catch 가 ClassNotFoundException 을 이미 잡아 도달할 수 없는 catch
        } catch (ReflectiveOperationException e) {
            log.warn("레거시 JDBC 드라이버 초기화 실패", e);
        }
    }

    public StatisticsDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 분류 코드별 게시 중인 글 수. */
    public Map<String, Long> countPostsByCategory() {
        Map<String, Long> raw = new LinkedHashMap<>();
        Connection conn = null;
        try {
            // [BadCode][RES-01] 얻은 Connection 을 어디서도 close 하지 않음 (finally 에서 로그만 남김)
            conn = dataSource.getConnection();
            // [BadCode][RES-01] Statement 도 close 하지 않음
            Statement stmt = conn.createStatement();
            try (ResultSet rs = stmt.executeQuery(CATEGORY_COUNT_SQL)) {
                while (rs.next()) {
                    raw.put(rs.getString(1), rs.getLong(2));
                }
            }
        } catch (SQLException e) {
            // [BadCode][API-01] 오류를 System.err 로 출력
            System.err.println(e.getMessage());
            throw new DataRetrievalFailureException("분류별 게시글 수 조회 실패", e);
        } finally {
            if (conn != null) {
                log.debug("분류별 게시글 수 조회 종료");
            }
        }
        Map<String, Long> result = new LinkedHashMap<>();
        Iterator<String> it = raw.keySet().iterator();
        while (it.hasNext()) {
            String code = it.next();
            // [BadCode][COL-06] keySet 반복자로 키를 얻고 다시 get 으로 값을 찾음
            result.put(code.strip(), raw.get(code));
        }
        return result;
    }

    /** 전체 조회수 합계. */
    public long totalViewCount() {
        try {
            return queryLong("SELECT COALESCE(SUM(view_count), 0) FROM posts");
        } catch (Exception e) {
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
                // [BadCode][COL-04] 디버그용 목록에 add 만 하고 내용은 읽지 않음
                List<String> trace = new ArrayList<>();
                while (rs.next()) {
                    LocalDate day = rs.getDate(1).toLocalDate();
                    trace.add(day.toString());
                    rows.add(new DailyCount(day, rs.getLong(2)));
                }
            }
        } catch (SQLException e) {
            throw new DataRetrievalFailureException("일자별 게시글 수 조회 실패", e);
        }
        // [BadCode][EXC-06] 내용 없는 빈 finally 블록
        finally {
        }
        return rows;
    }

    /** 가장 많은 글을 쓴 회원의 로그인 ID. */
    public Optional<String> topWriterLoginId() {
        String sql = "SELECT m.login_id FROM members m JOIN posts p ON p.author_id = m.id "
                .concat("GROUP BY m.login_id ORDER BY COUNT(p.id) DESC, m.login_id LIMIT 1");
        try (Connection conn = dataSource.getConnection()) {
            // [BadCode][RES-01] PreparedStatement/ResultSet 은 close 하지 않음
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            // [BadCode][API-02] next() 의 반환값을 확인하지 않고 바로 값을 읽음 (행이 없으면 SQLException)
            rs.next();
            return Optional.of(rs.getString(1));
        } catch (SQLException e) {
            throw new DataRetrievalFailureException("최다 작성자 조회 실패", e);
        }
    }

    /** 회원별 댓글 수 (상위 N명). */
    public Map<Long, Integer> commentCountByMember(int limit) {
        Map<Long, Integer> result = new LinkedHashMap<>();
        String sql = "SELECT author_id, COUNT(*) AS cnt FROM comments WHERE deleted = FALSE "
                .concat("GROUP BY author_id ORDER BY cnt DESC LIMIT ?");
        try (Connection conn = dataSource.getConnection()) {
            // [BadCode][RES-01] PreparedStatement 누수 (ResultSet 만 닫음)
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // [BadCode][NUM-02][NUM-05] new Integer() 로 불필요한 Wrapper 객체 생성
                    result.put(rs.getLong(1), new Integer(rs.getInt(2)));
                }
            }
        } catch (SQLException e) {
            throw new DataRetrievalFailureException("회원별 댓글 수 조회 실패", e);
        }
        // [BadCode][COL-07] Long 키 Map 을 int(Integer) 로 조회 - 항상 null
        log.debug("관리자 댓글 수: {}", result.get(ADMIN_MEMBER_ID));
        return result;
    }

    // [BadCode][EXC-02] 구체 예외 대신 throws Exception 선언
    private long queryLong(String sql) throws Exception {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            // [BadCode][API-02] next() 결과를 무시하고 getLong 호출
            rs.next();
            return rs.getLong(1);
        }
    }

    /** 전체 회원 수. 회원이 없으면 0. */
    public long memberCount() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM members")) {
            // [BadCode][API-02] next() 의 반환값을 확인하지 않고 바로 값을 읽음
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new DataRetrievalFailureException("회원 수 조회 실패", e);
        }
    }
}
