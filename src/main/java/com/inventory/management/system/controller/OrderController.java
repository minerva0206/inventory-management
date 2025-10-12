package com.inventory.management.system.controller;

import com.inventory.management.system.dto.OrderRequestDto;
import com.inventory.management.system.dto.OrderResponseDto;
import com.inventory.management.system.entity.User;
import com.inventory.management.system.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * Create a new order for the authenticated user.
     * The logged-in user is automatically set as the customer.
     */
    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(
            @RequestBody OrderRequestDto requestDto,
            Authentication authentication) {

        User loggedInUser = (User) authentication.getPrincipal(); // ✅ retrieve the user from JWT
        OrderResponseDto response = orderService.createOrder(requestDto, loggedInUser);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get all orders (paginated)
     * Accessible by any authenticated user.
     */
    @GetMapping
    public ResponseEntity<Page<OrderResponseDto>> getAllOrders(
            @RequestParam(name = "page", defaultValue = "0") Integer page,
            @RequestParam(name = "size", defaultValue = "20") Integer size,
            @RequestParam(name = "direction", defaultValue = "DESC") String direction,
            @RequestParam(name = "sort_by", defaultValue = "createdAt") String sortBy
    ) {
        return ResponseEntity.ok(orderService.getAllOrders(page, size, direction, sortBy));
    }

    /**
     * Get one order by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getOneOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOneOrder(id));
    }

    /**
     * Delete order - ADMIN only
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get all orders for a specific product.
     */
    @GetMapping("/by-product/{productId}")
    public ResponseEntity<List<OrderResponseDto>> getOrdersByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(orderService.getOrdersByProduct(productId));
    }

}
