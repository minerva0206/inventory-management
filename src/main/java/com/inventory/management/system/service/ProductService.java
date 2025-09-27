package com.inventory.management.system.service;

import com.inventory.management.system.dto.ProductRequestDto;
import com.inventory.management.system.dto.ProductResponseDto;
import com.inventory.management.system.entity.Category;
import com.inventory.management.system.entity.Product;
import com.inventory.management.system.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Map;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    private ModelMapper modelMapper = new ModelMapper();


    public Product createProduct(ProductRequestDto requestDto) {

        Product convertedProduct = modelMapper.map(requestDto, Product.class);
        convertedProduct.setId(null);
        convertedProduct.setCategory(new Category(requestDto.getCategoryId()));
        return productRepository.save(convertedProduct);

    }

    private boolean isValidSortField(String fieldName){
        return Arrays.stream(Product.class.getDeclaredFields())
                .anyMatch(field ->field.getName().equals(fieldName));
    }
    public Page<ProductResponseDto> getAllProducts(Integer page, Integer size, String direction, String sortBy, Long categoryId) {
        if (!this.isValidSortField(sortBy)) {
            sortBy = "createdAt";
        }
        Sort sort = direction.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending(): Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page,size,sort);
        Page<Product> productPage;
        if(categoryId !=null){
            productPage = this.productRepository.findByCategory(new Category(categoryId), pageable);
        }else{
            productPage = this.productRepository.findAll(pageable);
        }
        Page<ProductResponseDto> dtoPage =productPage.map(product-> modelMapper.map(product,ProductResponseDto.class));
                return dtoPage;
    }
    public Product updateProduct(Long id, ProductRequestDto productRequestDto) {
        //find the existing product
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id " + id));

        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(productRequestDto, existing);
        // Save updated product
        return productRepository.save(existing);

    }

    public Product getOneProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Entity with ID " + id + " not found"));
    }


}
