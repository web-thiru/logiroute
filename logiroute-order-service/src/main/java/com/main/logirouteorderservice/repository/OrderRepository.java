package com.main.logirouteorderservice.repository;

import com.main.logirouteorderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Ensures query scopes are bounded exclusively to a given tenant context
    List<Order> findByTenantId(String tenantId);
}