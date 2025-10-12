package com.inventory.management.system.dto;

public class OrderRequestDto {
    private Long productId;
    private Integer quantity;

    public OrderRequestDto() {}

    public OrderRequestDto(Long productId, Integer quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    // Getters & setters
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
