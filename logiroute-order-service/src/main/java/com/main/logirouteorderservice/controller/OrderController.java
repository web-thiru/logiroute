package com.main.logirouteorderservice.controller;

import com.main.logirouteorderservice.model.Order;
import com.main.logirouteorderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> placeOrder(
            @RequestBody Order order,
            @RequestHeader(value = "X-Tenant-ID", defaultValue = "DEFAULT_TENANT") String tenantId) {

        Order createdOrder = orderService.createOrder(order, tenantId);
        return ResponseEntity.ok(createdOrder);
    }
}