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

import com.example.board.domain.Comment;

/**
 * 댓글 테이블 접근.
 */
@Repository
public class CommentRepository {

    private static final RowMapper<Comment> MAPPER = CommentRepository::mapRow;

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public CommentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate).withTableName("comments").usingGeneratedKeyColumns("id");
    }

    public Optional<Comment> findById(Long id) {
        return jdbcTemplate.query("SELECT * FROM comments WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    public List<Comment> findByPost(Long postId) {
        return jdbcTemplate.query("SELECT * FROM comments WHERE post_id = ? ORDER BY id", MAPPER, postId);
    }

    public int countByPost(Long postId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM comments WHERE post_id = ? AND deleted = FALSE", Integer.class, postId);
        return count == null ? 0 : count;
    }

    public Comment insert(Comment comment) {
        Map<String, Object> params = new HashMap<>();
        params.put("post_id", comment.getPostId());
        params.put("author_id", comment.getAuthorId());
        params.put("parent_id", comment.getParentId());
        params.put("content", comment.getContent());
        params.put("deleted", comment.isDeleted());
        params.put("created_at", JdbcSupport.toTimestamp(comment.getCreatedAt()));
        params.put("updated_at", JdbcSupport.toTimestamp(comment.getUpdatedAt()));
        Number key = insert.executeAndReturnKey(params);
        comment.setId(key.longValue());
        return comment;
    }

    public void markDeleted(Long commentId) {
        jdbcTemplate.update("UPDATE comments SET deleted = TRUE WHERE id = ?", commentId);
    }

    private static Comment mapRow(ResultSet rs, int rowNum) throws SQLException {
        Comment comment = new Comment();
        comment.setId(rs.getLong("id"));
        comment.setPostId(rs.getLong("post_id"));
        comment.setAuthorId(rs.getLong("author_id"));
        long parentId = rs.getLong("parent_id");
        if (!rs.wasNull()) {
            comment.setParentId(parentId);
        }
        comment.setContent(rs.getString("content"));
        comment.setDeleted(rs.getBoolean("deleted"));
        comment.setCreatedAt(JdbcSupport.toLocal(rs.getTimestamp("created_at")));
        comment.setUpdatedAt(JdbcSupport.toLocal(rs.getTimestamp("updated_at")));
        return comment;
    }
}
