package com.grp4.tiffinmarketplace.repository;

import com.grp4.tiffinmarketplace.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerId(Long customerId);

    List<Order> findByCookId(Long cookId);

    // Powers the cook's daily dashboard: "Anita - Veg Thali x1, Rahul - Paneer Curry x2..."
    List<Order> findByCookIdAndOrderDate(Long cookId, LocalDate orderDate);

    List<Order> findByCookIdAndStatus(Long cookId, Order.Status status);
}
