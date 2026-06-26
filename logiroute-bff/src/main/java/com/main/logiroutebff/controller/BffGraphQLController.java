package com.main.logiroutebff.controller;

import com.main.logiroutebff.dto.DriverCoordinates;
import com.main.logiroutebff.dto.Order;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;

import java.time.Duration;

@Controller
public class BffGraphQLController {

    // Handles: query { getOrderDetails(orderId: "123") { id status } }
    @QueryMapping
    public Order getOrderDetails(@Argument String orderId) {
        // Mock data representing a downstream REST lookup response
        return new Order(orderId, "PICKED_UP", "100 Innovation Way, Bengaluru", "TENANT_A");
    }

    // Handles: subscription { watchDriverLocation(driverId: "99") { latitude longitude } }
    @SubscriptionMapping
    public Flux<DriverCoordinates> watchDriverLocation(@Argument String driverId) {
        // Simulates a continuous stream of driver coordinates emitting every 1 second
        return Flux.interval(Duration.ofSeconds(1))
                .map(tick -> new DriverCoordinates(
                        driverId,
                        12.9716 + (tick * 0.0001), // Simulates movement through Bengaluru coordinates
                        77.5946 + (tick * 0.0001)
                ));
    }
}