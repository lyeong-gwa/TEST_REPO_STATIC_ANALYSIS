package com.example.board.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.example.board.domain.AuditEvent;

/**
 * 감사 로그 테이블 접근.
 */
@Repository
public class AuditRepository {

    private static final RowMapper<AuditEvent> MAPPER = (rs, rowNum) -> new AuditEvent(
            rs.getLong("id"), rs.getObject("actor_id", Long.class), rs.getString("action"),
            rs.getString("target"), rs.getString("client_ip"), JdbcSupport.toLocal(rs.getTimestamp("occurred_at")));

    private final JdbcTemplate jdbcTemplate;

    public AuditRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insertAll(List<AuditEvent> events) {
        jdbcTemplate.batchUpdate(
                "INSERT INTO audit_events (actor_id, action, target, client_ip, occurred_at) VALUES (?, ?, ?, ?, ?)",
                events, events.size(), (ps, event) -> {
                    ps.setObject(1, event.actorId());
                    ps.setString(2, event.action());
                    ps.setString(3, event.target());
                    ps.setString(4, event.clientIp());
                    ps.setTimestamp(5, JdbcSupport.toTimestamp(event.occurredAt()));
                });
    }

    public List<AuditEvent> findRecent(int limit) {
        return jdbcTemplate.query("SELECT * FROM audit_events ORDER BY id DESC LIMIT ?", MAPPER, limit);
    }

    public List<AuditEvent> findByAction(String action, int limit) {
        return jdbcTemplate.query("SELECT * FROM audit_events WHERE action = ? ORDER BY id DESC LIMIT ?",
                MAPPER, action, limit);
    }
}
