package com.inventory.management.system.repository;

import com.inventory.management.system.entity.Category;
import com.inventory.management.system.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByName(String name);

    Page<Product> findByCategory(Category category, Pageable pageable);
    Page<Product> findByCategoryAndDeletedFalse(Category category, Pageable pageable);
    Page<Product> findAllByDeletedFalse(Pageable pageable);
    Optional<Product> findByIdAndDeletedFalse(Long id);
    Optional<Product> findByIdAndDeletedTrue(Long id);

    List<Product> findByQuantityLessThanAndDeletedFalse(Integer threshold);
}
