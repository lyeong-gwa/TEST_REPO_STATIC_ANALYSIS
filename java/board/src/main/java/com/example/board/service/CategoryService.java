package com.example.board.service;

import java.util.List;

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
        // [GoodCode][OOP-19] 해시 구조에 넣지 않고 조회 결과를 그대로 반환
        return categoryRepository.findAll();
    }

    public Category getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException(String.format("분류가 없습니다: %d", categoryId)));
    }

    /** 분류 코드로 찾는다. 주소창에서 소문자로 들어와도 찾을 수 있게 대소문자를 무시한다. */
    public Category getByCode(String code) {
        for (Category category : categoryRepository.findAll()) {
            // [GoodCode][STR-05] equalsIgnoreCase 로 비교
            if (category.getCode().equalsIgnoreCase(code)) {
                return category;
            }
        }
        // [GoodCode][STR-17] 문자열을 그대로 서식 인자로 넘김
        throw new NotFoundException(String.format("분류 코드가 없습니다: %s", code));
    }

    /** 공지 분류는 관리자 이상만, 그 외는 쓰기 가능 분류에 누구나 쓸 수 있다. */
    public boolean canWrite(Category category, Member writer) {
        if (!category.isWritable() || !writer.isActive()) {
            return false;
        }
        // [GoodCode][TYP-01] 문자열 내용은 equals 로 비교
        if (NOTICE_CODE.equals(category.getCode())) {
            return writer.getRole().atLeast(MemberRole.MANAGER);
        }
        return true;
    }
}
