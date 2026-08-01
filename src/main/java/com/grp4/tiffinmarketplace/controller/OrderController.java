package com.grp4.tiffinmarketplace.controller;

import com.grp4.tiffinmarketplace.dto.OrderDTO;
import com.grp4.tiffinmarketplace.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Anita selects one Veg Thali and confirms. Radius + stock checks happen inside the service.
    @PostMapping
    public ResponseEntity<OrderDTO.Response> placeOrder(@Valid @RequestBody OrderDTO.PlaceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(request));
    }

    // Priya's noon dashboard: "Anita - Veg Thali x1, Rahul - Paneer Curry x2..."
    @GetMapping("/cooks/{cookId}/today")
    public ResponseEntity<List<OrderDTO.Response>> getTodaysOrdersForCook(@PathVariable Long cookId) {
        return ResponseEntity.ok(orderService.getTodaysOrdersForCook(cookId));
    }

    @GetMapping("/customers/{customerId}")
    public ResponseEntity<List<OrderDTO.Response>> getOrdersForCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(orderService.getOrdersForCustomer(customerId));
    }

    // Priya marks Prepared, then Delivered
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderDTO.Response> updateStatus(@PathVariable Long orderId,
                                                          @Valid @RequestBody OrderDTO.StatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateStatus(orderId, request.getStatus()));
    }

    // That evening, Anita rates Priya 5 stars
    @PostMapping("/{orderId}/rating")
    public ResponseEntity<OrderDTO.Response> rateOrder(@PathVariable Long orderId,
                                                       @Valid @RequestBody OrderDTO.RatingRequest request) {
        return ResponseEntity.ok(orderService.rateOrder(orderId, request));
    }
}
