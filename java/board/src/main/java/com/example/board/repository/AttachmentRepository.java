package com.example.board.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import com.example.board.domain.Attachment;

/**
 * 첨부파일 메타데이터 테이블 접근.
 */
@Repository
public class AttachmentRepository {

    private static final RowMapper<Attachment> MAPPER = (rs, rowNum) -> {
        Attachment attachment = new Attachment();
        attachment.setId(rs.getLong("id"));
        attachment.setPostId(rs.getLong("post_id"));
        attachment.setOriginalName(rs.getString("original_name"));
        attachment.setStoredName(rs.getString("stored_name"));
        attachment.setSize(rs.getLong("size_bytes"));
        attachment.setContentType(rs.getString("content_type"));
        attachment.setCreatedAt(JdbcSupport.toLocal(rs.getTimestamp("created_at")));
        return attachment;
    };

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public AttachmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate).withTableName("attachments").usingGeneratedKeyColumns("id");
    }

    public Optional<Attachment> findById(Long id) {
        return jdbcTemplate.query("SELECT * FROM attachments WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    public List<Attachment> findByPost(Long postId) {
        return jdbcTemplate.query("SELECT * FROM attachments WHERE post_id = ? ORDER BY id", MAPPER, postId);
    }

    public Attachment insert(Attachment attachment) {
        Map<String, Object> params = new HashMap<>();
        params.put("post_id", attachment.getPostId());
        params.put("original_name", attachment.getOriginalName());
        params.put("stored_name", attachment.getStoredName());
        params.put("size_bytes", attachment.getSize());
        params.put("content_type", attachment.getContentType());
        params.put("created_at", JdbcSupport.toTimestamp(attachment.getCreatedAt()));
        Number key = insert.executeAndReturnKey(params);
        attachment.setId(key.longValue());
        return attachment;
    }

    public void delete(Long id) {
        jdbcTemplate.update("DELETE FROM attachments WHERE id = ?", id);
    }
}
