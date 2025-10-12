package com.inventory.management.system.service;

import com.inventory.management.system.dto.ProductRequestDto;
import com.inventory.management.system.dto.ProductResponseDto;
import com.inventory.management.system.entity.Category;
import com.inventory.management.system.entity.Product;
import com.inventory.management.system.repository.CategoryRepository;
import com.inventory.management.system.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    private boolean isValidSortField(String fieldName) {
        if (fieldName == null) return false;
        return Arrays.stream(Product.class.getDeclaredFields())
                .anyMatch(field -> field.getName().equals(fieldName));
    }

    // Create product
    public ProductResponseDto createProduct(ProductRequestDto requestDto) {
        Product product = modelMapper.map(requestDto, Product.class);
        product.setId(null);

        Category category = categoryRepository.findById(requestDto.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id " + requestDto.getCategoryId()));
        product.setCategory(category);
        product.setDeleted(false);
        product.setDeletedAt(null);

        Product saved = productRepository.save(product);
        return modelMapper.map(saved, ProductResponseDto.class);
    }

    // Get all products
    public Page<ProductResponseDto> getAllProducts(Integer page, Integer size, String direction, String sortBy, Long categoryId) {
        if (!isValidSortField(sortBy)) sortBy = "createdAt";
        Sort sort = "asc".equalsIgnoreCase(direction) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage;
        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new EntityNotFoundException("Category not found with id " + categoryId));
            productPage = productRepository.findByCategoryAndDeletedFalse(category, pageable);
        } else {
            productPage = productRepository.findAllByDeletedFalse(pageable);
        }

        return productPage.map(p -> modelMapper.map(p, ProductResponseDto.class));
    }

    // Get one product
    public ProductResponseDto getOneProduct(Long id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id " + id));
        return modelMapper.map(product, ProductResponseDto.class);
    }

    // Update product
    public ProductResponseDto updateProduct(Long id, ProductRequestDto requestDto) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id " + id));

        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());

        modelMapper.map(requestDto, existing);

        if (requestDto.getCategoryId() != null) {
            Category category = categoryRepository.findById(requestDto.getCategoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Category not found with id " + requestDto.getCategoryId()));
            existing.setCategory(category);
        }

        existing.setId(id);

        Product saved = productRepository.save(existing);
        return modelMapper.map(saved, ProductResponseDto.class);
    }

    // Soft delete product
    public void deleteProduct(Long id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id " + id));
        product.setDeleted(true);
        product.setDeletedAt(LocalDateTime.now());
        productRepository.save(product);
    }

    // Restore soft-deleted product
    public void restoreProduct(Long id) {
        Product product = productRepository.findByIdAndDeletedTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Deleted product not found with id " + id));
        product.setDeleted(false);
        product.setDeletedAt(null);
        productRepository.save(product);
    }
    public List<ProductResponseDto> notifyLowStock(int threshold) {
        List<Product> lowStockProducts = productRepository.findByQuantityLessThanAndDeletedFalse(threshold);
        return lowStockProducts.stream()
                .map(product -> modelMapper.map(product, ProductResponseDto.class))
                .collect(Collectors.toList());
    }
}
