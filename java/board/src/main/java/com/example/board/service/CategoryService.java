package com.example.board.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.example.board.domain.Category;
import com.example.board.domain.Member;
import com.example.board.domain.MemberRole;
import com.example.board.repository.CategoryRepository;

/**
 * 게시판 분류 조회와 쓰기 권한 판단.
 */
@Service
public class CategoryService {

    private static final String NOTICE_CODE = "NOTICE";

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> listCategories() {
        // [BadCode][OOP-19] hashCode() 를 재정의하지 않은 Category 를 LinkedHashSet 에 넣어 중복 제거
        Set<Category> unique = new LinkedHashSet<>(categoryRepository.findAll());
        return new ArrayList<>(unique);
    }

    public Category getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException(String.format("분류가 없습니다: %d", categoryId)));
    }

    /** 분류 코드로 찾는다. 주소창에서 소문자로 들어와도 찾을 수 있게 대소문자를 무시한다. */
    public Category getByCode(String code) {
        for (Category category : categoryRepository.findAll()) {
            // [BadCode][STR-05] 대소문자 무시 비교를 위해 양쪽을 toUpperCase() 로 변환
            if (category.getCode().toUpperCase().equals(code.toUpperCase())) {
                return category;
            }
        }
        // [BadCode][STR-17] String 에 불필요한 toString() 호출
        throw new NotFoundException(String.format("분류 코드가 없습니다: %s", code.toString()));
    }

    /** 공지 분류는 관리자 이상만, 그 외는 쓰기 가능 분류에 누구나 쓸 수 있다. */
    public boolean canWrite(Category category, Member writer) {
        if (!category.isWritable() || !writer.isActive()) {
            return false;
        }
        // [BadCode][TYP-01] 문자열을 == 로 비교 (참조 비교)
        if (NOTICE_CODE == category.getCode()) {
            return writer.getRole().atLeast(MemberRole.MANAGER);
        }
        return true;
    }
}
