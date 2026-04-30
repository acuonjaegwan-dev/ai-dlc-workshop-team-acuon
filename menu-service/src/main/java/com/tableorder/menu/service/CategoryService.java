package com.tableorder.menu.service;

import com.tableorder.menu.domain.Category;
import com.tableorder.menu.dto.CategoryCreateRequest;
import com.tableorder.menu.dto.CategoryDto;
import com.tableorder.menu.exception.DuplicateResourceException;
import com.tableorder.menu.exception.ResourceNotFoundException;
import com.tableorder.menu.exception.BusinessRuleException;
import com.tableorder.menu.repository.CategoryRepository;
import com.tableorder.menu.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final MenuRepository menuRepository;

    @Transactional(readOnly = true)
    public List<CategoryDto> getCategories(Long storeId) {
        return categoryRepository.findByStoreIdOrderBySortOrderAsc(storeId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public CategoryDto createCategory(Long storeId, CategoryCreateRequest request) {
        if (categoryRepository.existsByStoreIdAndName(storeId, request.getName())) {
            throw new DuplicateResourceException("Category name already exists");
        }

        Category category = Category.builder()
                .storeId(storeId)
                .name(request.getName())
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .build();

        Category saved = categoryRepository.save(category);
        log.info("Category created: storeId={}, categoryId={}", storeId, saved.getId());
        return toDto(saved);
    }

    @Transactional
    public CategoryDto updateCategory(Long storeId, Long categoryId, CategoryCreateRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .filter(c -> c.getStoreId().equals(storeId))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        category.update(request.getName(), request.getSortOrder());
        return toDto(category);
    }

    @Transactional
    public void deleteCategory(Long storeId, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .filter(c -> c.getStoreId().equals(storeId))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (menuRepository.existsByCategoryId(categoryId)) {
            throw new BusinessRuleException("Cannot delete category with existing menus");
        }

        categoryRepository.delete(category);
        log.info("Category deleted: storeId={}, categoryId={}", storeId, categoryId);
    }

    private CategoryDto toDto(Category category) {
        return CategoryDto.builder()
                .id(category.getId())
                .storeId(category.getStoreId())
                .name(category.getName())
                .sortOrder(category.getSortOrder())
                .build();
    }
}
