package com.example.board.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import com.example.board.domain.Member;
import com.example.board.domain.MemberRole;

/**
 * 회원 테이블 접근.
 */
@Repository
public class MemberRepository {

    private static final RowMapper<Member> MAPPER = MemberRepository::mapRow;

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate).withTableName("members").usingGeneratedKeyColumns("id");
    }

    public Optional<Member> findById(Long id) {
        List<Member> found = jdbcTemplate.query("SELECT * FROM members WHERE id = ?", MAPPER, id);
        return found.stream().findFirst();
    }

    public Optional<Member> findByLoginId(String loginId) {
        List<Member> found = jdbcTemplate.query("SELECT * FROM members WHERE login_id = ?", MAPPER, loginId);
        return found.stream().findFirst();
    }

    public boolean existsByLoginId(String loginId) {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM members WHERE login_id = ?",
                Integer.class, loginId);
        return count != null && count > 0;
    }

    public List<Member> findAll() {
        return jdbcTemplate.query("SELECT * FROM members ORDER BY id", MAPPER);
    }

    public Member insert(Member member) {
        Map<String, Object> params = new HashMap<>();
        params.put("login_id", member.getLoginId());
        params.put("nickname", member.getNickname());
        params.put("email", member.getEmail());
        params.put("password_hash", member.getPasswordHash());
        params.put("role", member.getRole().name());
        params.put("active", member.isActive());
        params.put("created_at", JdbcSupport.toTimestamp(member.getCreatedAt()));
        params.put("updated_at", JdbcSupport.toTimestamp(member.getUpdatedAt()));
        Number key = insert.executeAndReturnKey(params);
        member.setId(key.longValue());
        return member;
    }

    public void update(Member member) {
        jdbcTemplate.update("UPDATE members SET nickname = ?, email = ?, role = ?, active = ?, updated_at = ? WHERE id = ?",
                member.getNickname(), member.getEmail(), member.getRole().name(), member.isActive(),
                JdbcSupport.toTimestamp(member.getUpdatedAt()), member.getId());
    }

    private static Member mapRow(ResultSet rs, int rowNum) throws SQLException {
        Member member = new Member(rs.getString("login_id"), rs.getString("nickname"), rs.getString("email"));
        member.setId(rs.getLong("id"));
        member.setPasswordHash(rs.getString("password_hash"));
        member.setRole(MemberRole.valueOf(rs.getString("role")));
        member.setActive(rs.getBoolean("active"));
        member.setCreatedAt(JdbcSupport.toLocal(rs.getTimestamp("created_at")));
        member.setUpdatedAt(JdbcSupport.toLocal(rs.getTimestamp("updated_at")));
        return member;
    }
}
