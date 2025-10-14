package com.inventory.management.system.service;

import com.inventory.management.system.dto.OrderRequestDto;
import com.inventory.management.system.dto.OrderResponseDto;
import com.inventory.management.system.entity.Order;
import com.inventory.management.system.entity.OrderStatus;
import com.inventory.management.system.entity.Product;
import com.inventory.management.system.entity.User;
import com.inventory.management.system.repository.OrderRepository;
import com.inventory.management.system.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ModelMapper modelMapper;

    // Generate order number before saving
    private String generateOrderNumber() {
        return "ORD-" + java.time.Year.now() + "-" + System.currentTimeMillis();
    }

    // Now accepts logged-in User from controller to create order
    public OrderResponseDto createOrder(OrderRequestDto requestDto, User user) {
        Product product = productRepository.findById(requestDto.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id " + requestDto.getProductId()));

        if (product.getQuantity() < requestDto.getQuantity()) {
            throw new IllegalArgumentException("Not enough stock for product: " + product.getName());
        }

        // decrease stock
        product.setQuantity(product.getQuantity() - requestDto.getQuantity());
        productRepository.save(product);

        Double totalPrice = product.getPrice() * requestDto.getQuantity();

        // Generate order number first
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setProduct(product);
        order.setQuantity(requestDto.getQuantity());
        order.setTotalPrice(totalPrice);
        order.setCustomer(user);
        order.setStatus(OrderStatus.PENDING);

        Order saved = orderRepository.save(order);

        return modelMapper.map(saved, OrderResponseDto.class);
    }

    public Page<OrderResponseDto> getAllOrders(Integer page, Integer size, String direction, String sortBy) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        return orderRepository.findAll(pageable)
                .map(order -> modelMapper.map(order, OrderResponseDto.class));
    }

    public OrderResponseDto getOneOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id " + id));
        return modelMapper.map(order, OrderResponseDto.class);
    }

    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new EntityNotFoundException("Order not found with id " + id);
        }
        orderRepository.deleteById(id);
    }

    public List<OrderResponseDto> getOrdersByProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id " + productId));

        List<Order> orders = orderRepository.findByProduct(product);

        return orders.stream()
                .map(order -> modelMapper.map(order, OrderResponseDto.class))
                .collect(Collectors.toList());
    }
}
