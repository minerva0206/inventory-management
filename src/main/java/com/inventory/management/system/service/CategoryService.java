package com.inventory.management.system.service;

import com.inventory.management.system.dto.CategoryResponseDto;
import com.inventory.management.system.entity.Category;
import com.inventory.management.system.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper; // Injected from Spring bean


    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Create category
    public CategoryResponseDto createCategory(Category requestDto) {
        Category category = modelMapper.map(requestDto, Category.class);
        category.setDeleted(false);
        category.setDeletedAt(null);
        Category saved = categoryRepository.save(category);
        return modelMapper.map(saved, CategoryResponseDto.class);
    }

    // Get all categories
    public List<CategoryResponseDto> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
                .filter(c -> !Boolean.TRUE.equals(c.getDeleted()))
                .map(c -> modelMapper.map(c, CategoryResponseDto.class))
                .collect(Collectors.toList());
    }

    // Get one category
    public CategoryResponseDto getOneCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id " + id));
        if (Boolean.TRUE.equals(category.getDeleted())) {
            throw new EntityNotFoundException("Category not found with id " + id);
        }
        return modelMapper.map(category, CategoryResponseDto.class);
    }

    // Update category
    public CategoryResponseDto updateCategory(Long id, Category requestDto) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id " + id));
        if (requestDto.getName() != null) existing.setName(requestDto.getName());
        if (requestDto.getDescription() != null) existing.setDescription(requestDto.getDescription());
        Category saved = categoryRepository.save(existing);
        return modelMapper.map(saved, CategoryResponseDto.class);
    }

    // Soft delete
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id " + id));
        category.setDeleted(true);
        category.setDeletedAt(LocalDateTime.now());
        categoryRepository.save(category);
    }

    // Restore soft-deleted
    public void restoreCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id " + id));
        if (!Boolean.TRUE.equals(category.getDeleted())) {
            throw new IllegalStateException("Category is not deleted");
        }
        category.setDeleted(false);
        category.setDeletedAt(null);
        categoryRepository.save(category);
    }
}
