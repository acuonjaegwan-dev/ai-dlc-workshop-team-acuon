package com.tableorder.menu.controller;

import com.tableorder.menu.dto.CategoryCreateRequest;
import com.tableorder.menu.dto.CategoryDto;
import com.tableorder.menu.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores/{storeId}/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<CategoryDto>> getCategories(@PathVariable Long storeId) {
        return ResponseEntity.ok(categoryService.getCategories(storeId));
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(
            @PathVariable Long storeId, @Valid @RequestBody CategoryCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryService.createCategory(storeId, request));
    }

    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryDto> updateCategory(
            @PathVariable Long storeId, @PathVariable Long categoryId,
            @Valid @RequestBody CategoryCreateRequest request) {
        return ResponseEntity.ok(categoryService.updateCategory(storeId, categoryId, request));
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long storeId, @PathVariable Long categoryId) {
        categoryService.deleteCategory(storeId, categoryId);
        return ResponseEntity.noContent().build();
    }
}
