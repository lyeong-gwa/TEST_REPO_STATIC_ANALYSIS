package com.example.board.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import com.example.board.domain.Post;
import com.example.board.domain.PostStatus;
import com.example.board.support.TextUtils;

/**
 * 게시글 테이블 접근.
 */
@Repository
public class PostRepository {

    private static final RowMapper<Post> MAPPER = PostRepository::mapRow;
    private static final String SELECT_ALL = "SELECT * FROM posts ";

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public PostRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate).withTableName("posts").usingGeneratedKeyColumns("id");
    }

    public Optional<Post> findById(Long id) {
        List<Post> found = jdbcTemplate.query(SELECT_ALL.concat("WHERE id = ?"), MAPPER, id);
        return found.stream().findFirst();
    }

    public List<Post> findPage(Long categoryId, PostStatus status, int offset, int limit) {
        // [BadCode][COL-05] 정렬 규칙 Map 을 만들기만 하고 값은 넣지 않은 채 조회만 함
        Map<PostStatus, String> orderByStatus = new HashMap<>();
        String orderBy = Optional.ofNullable(orderByStatus.get(status)).orElse("notice DESC, id DESC");
        return jdbcTemplate.query(SELECT_ALL.concat("WHERE category_id = ? AND status = ? ORDER BY ")
                .concat(orderBy).concat(" LIMIT ? OFFSET ?"), MAPPER, categoryId, status.getCode(), limit, offset);
    }

    public int countByCategory(Long categoryId, PostStatus status) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM posts WHERE category_id = ? AND status = ?",
                Integer.class, categoryId, status.getCode());
        return count == null ? 0 : count;
    }

    public List<Post> findByAuthor(Long authorId) {
        return jdbcTemplate.query(SELECT_ALL.concat("WHERE author_id = ? ORDER BY id DESC"), MAPPER, authorId);
    }

    public List<Post> findMostViewed(int limit) {
        // [BadCode][STR-07][STR-02] 'P' 와 ORDER 사이 공백 누락 ("...'P'ORDER BY ..."), 문자열을 + 로 연결
        return jdbcTemplate.query(SELECT_ALL.concat("WHERE status = 'P'" + "ORDER BY view_count DESC, id DESC LIMIT ?"),
                MAPPER, limit);
    }

    public List<Post> searchTitleOrContent(String likePattern, int limit) {
        return jdbcTemplate.query(SELECT_ALL.concat(
                "WHERE status = ? AND (title ILIKE ? OR content ILIKE ?) ORDER BY id DESC LIMIT ?"),
                MAPPER, PostStatus.PUBLISHED.getCode(), likePattern, likePattern, limit);
    }

    public Post insert(Post post) {
        Map<String, Object> params = new HashMap<>();
        params.put("category_id", post.getCategoryId());
        params.put("author_id", post.getAuthorId());
        params.put("title", post.getTitle());
        params.put("content", post.getContent());
        params.put("status", post.getStatus().getCode());
        params.put("view_count", post.getViewCount());
        params.put("like_count", post.getLikeCount());
        params.put("notice", post.isNotice());
        params.put("tags", TextUtils.joinTags(post.getTags()));
        params.put("created_at", JdbcSupport.toTimestamp(post.getCreatedAt()));
        params.put("updated_at", JdbcSupport.toTimestamp(post.getUpdatedAt()));
        Number key = insert.executeAndReturnKey(params);
        // [BadCode][NUM-03][NUM-05] new Long() 으로 불필요한 Wrapper 객체 생성
        post.setId(new Long(key.longValue()));
        return post;
    }

    public void update(Post post) {
        jdbcTemplate.update(
                "UPDATE posts SET category_id = ?, title = ?, content = ?, status = ?, notice = ?, tags = ?, updated_at = ? WHERE id = ?",
                post.getCategoryId(), post.getTitle(), post.getContent(), post.getStatus().getCode(), post.isNotice(),
                TextUtils.joinTags(post.getTags()), JdbcSupport.toTimestamp(post.getUpdatedAt()), post.getId());
    }

    public void addViewCount(Long postId, int delta) {
        jdbcTemplate.update("UPDATE posts SET view_count = view_count + ? WHERE id = ?", delta, postId);
    }

    public void updateLikeCount(Long postId, int likeCount) {
        jdbcTemplate.update("UPDATE posts SET like_count = ? WHERE id = ?", likeCount, postId);
    }

    /** 좋아요를 기록한다. 이미 누른 회원이면 false. */
    public boolean addLike(Long postId, Long memberId) {
        try {
            jdbcTemplate.update("INSERT INTO post_likes (post_id, member_id) VALUES (?, ?)", postId, memberId);
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    public int countLikes(Long postId) {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM post_likes WHERE post_id = ?",
                Integer.class, postId);
        return count == null ? 0 : count;
    }

    private static Post mapRow(ResultSet rs, int rowNum) throws SQLException {
        Post post = new Post();
        post.setId(rs.getLong("id"));
        post.setCategoryId(rs.getLong("category_id"));
        post.setAuthorId(rs.getLong("author_id"));
        post.setTitle(rs.getString("title"));
        post.setContent(rs.getString("content"));
        post.setStatus(PostStatus.fromCode(rs.getString("status")).orElse(PostStatus.HIDDEN));
        post.setViewCount(rs.getInt("view_count"));
        post.setLikeCount(rs.getInt("like_count"));
        post.setNotice(rs.getBoolean("notice"));
        post.setTags(TextUtils.splitTags(rs.getString("tags")));
        post.setCreatedAt(JdbcSupport.toLocal(rs.getTimestamp("created_at")));
        post.setUpdatedAt(JdbcSupport.toLocal(rs.getTimestamp("updated_at")));
        return post;
    }
}
