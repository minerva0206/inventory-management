package com.inventory.management.system.controller;

import com.inventory.management.system.dto.ProductRequestDto;
import com.inventory.management.system.dto.ProductResponseDto;
import com.inventory.management.system.entity.Product;
import com.inventory.management.system.service.ProductService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("api/product")
public class ProductController {

    private ModelMapper modelMapper = new ModelMapper();

    @Autowired
    private ProductService productService;


    @PostMapping
    public ResponseEntity<ProductResponseDto> createProduct(@RequestBody @Validated ProductRequestDto requestDto) {
        Product product = productService.createProduct(requestDto);
        ProductResponseDto responseDto = modelMapper.map(product, ProductResponseDto.class);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @GetMapping()
    public ResponseEntity<Page<ProductResponseDto>> getAllProducts(@RequestParam(name = "page", defaultValue = "0", required = false) Integer page,
             @RequestParam(name = "size", defaultValue = "20", required = false) Integer size,
             @RequestParam(name = "direction",defaultValue = "DESC", required = false)String direction,
             @RequestParam(name = "sort_by", defaultValue = "createdAt", required = false)String sortBy,
             @RequestParam(name = "category_id", required = false) Long categoryId){
        return new ResponseEntity<>(productService.getAllProducts(page,size,direction,sortBy,categoryId), HttpStatus.OK);
    }
    @PatchMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable("id") Long id,
                                                 @RequestBody ProductRequestDto productRequestDto){
        Product product = productService.updateProduct(id,productRequestDto);
        return new ResponseEntity<>(product, HttpStatus.OK);
    }

}
