package com.example.board.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.example.board.domain.Category;

/**
 * 게시판 분류 테이블 접근.
 */
@Repository
public class CategoryRepository {

    private static final RowMapper<Category> MAPPER = (rs, rowNum) -> {
        Category category = new Category(rs.getLong("id"), rs.getString("code"), rs.getString("name"),
                rs.getInt("sort_order"));
        category.setWritable(rs.getBoolean("writable"));
        return category;
    };

    private final JdbcTemplate jdbcTemplate;

    public CategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Category> findAll() {
        return jdbcTemplate.query("SELECT * FROM categories ORDER BY sort_order, id", MAPPER);
    }

    public Optional<Category> findById(Long id) {
        return jdbcTemplate.query("SELECT * FROM categories WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    public Optional<Category> findByCode(String code) {
        return jdbcTemplate.query("SELECT * FROM categories WHERE code = ?", MAPPER, code).stream().findFirst();
    }
}
