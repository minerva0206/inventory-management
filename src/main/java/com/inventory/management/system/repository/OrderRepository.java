package com.inventory.management.system.repository;

import com.inventory.management.system.entity.Order;
import com.inventory.management.system.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByProduct(Product product);

}
