package com.inventory.management.system.dto;

import java.time.LocalDateTime;

public class OrderResponseDto {
    private Long id;
    private String orderNumber;
    private ProductResponseDto product;
    private UserResponseDto customer; // NEW: simplified user info
    private Integer quantity;
    private Double totalPrice;
    private LocalDateTime createdAt;

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public ProductResponseDto getProduct() { return product; }
    public void setProduct(ProductResponseDto product) { this.product = product; }

    public UserResponseDto getCustomer() { return customer; }
    public void setCustomer(UserResponseDto customer) { this.customer = customer; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
