package com.inventory.management.system.controller;

import com.inventory.management.system.dto.CategoryResponseDto;
import com.inventory.management.system.entity.Category;
import com.inventory.management.system.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Create category
    @PostMapping
    public ResponseEntity<CategoryResponseDto> createCategory(@RequestBody Category category) {
        CategoryResponseDto created = categoryService.createCategory(category);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // Get all categories (non-deleted)
    @GetMapping
    public ResponseEntity<List<CategoryResponseDto>> getAllCategories() {
        List<CategoryResponseDto> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    // Get one category
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> getOneCategory(@PathVariable Long id) {
        CategoryResponseDto category = categoryService.getOneCategory(id);
        return ResponseEntity.ok(category);
    }

    // Update category (partial)

    @PatchMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> updateCategory(@PathVariable Long id,
                                                              @RequestBody Category category) {
        CategoryResponseDto updated = categoryService.updateCategory(id, category);
        return ResponseEntity.ok(updated);
    }

    // Soft delete category

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    // Restore soft-deleted category

    @PutMapping("/restore/{id}")
    public ResponseEntity<Void> restoreCategory(@PathVariable Long id) {
        categoryService.restoreCategory(id);
        return ResponseEntity.noContent().build();
    }
}
