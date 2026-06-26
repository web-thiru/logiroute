package com.main.logirouteorderservice.service;

import com.main.logirouteorderservice.event.OrderCreatedEvent;
import com.main.logirouteorderservice.model.Order;
import com.main.logirouteorderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "orders-lifecycle";

    @Transactional
    public Order createOrder(Order order, String tenantId) {
        order.setTenantId(tenantId);
        order.setStatus("CREATED");

        // 1. Persist securely to PostgreSQL
        Order savedOrder = orderRepository.save(order);
        log.info("Order saved successfully inside DB: ID {}", savedOrder.getId());

        // 2. Broadcast the state modification asynchronously to Kafka Partition Mesh
        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getDestinationAddress(),
                savedOrder.getTenantId()
        );

        // Use tenantId as the routing key to guarantee absolute sequencing per tenant profile
        kafkaTemplate.send(TOPIC, tenantId, event);
        log.info("Dispatched OrderCreatedEvent to Kafka topic '{}' for Tenant '{}'", TOPIC, tenantId);

        return savedOrder;
    }
}