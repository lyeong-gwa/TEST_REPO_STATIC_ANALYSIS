package com.example.board.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.board.domain.Category;
import com.example.board.service.CategoryService;

/**
 * 게시판 분류 API.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<Category> list() {
        return categoryService.listCategories();
    }

    @GetMapping("/{code}")
    public Category byCode(@PathVariable String code) {
        return categoryService.getByCode(code);
    }
}
