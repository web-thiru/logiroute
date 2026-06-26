package com.main.logiroutematchingengine.consumer;

import com.main.logiroutematchingengine.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Point;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderMatchingConsumer {

    private final StringRedisTemplate redisTemplate;

    @KafkaListener(topics = "orders-lifecycle", groupId = "logiroute-matching-group")
    public void consumeOrderEvent(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent from Kafka -> Order ID: {}, Tenant: {}",
                event.getOrderId(), event.getTenantId());

        // 1. Locate the correct isolated multi-tenant Geospatial key
        String redisKey = "drivers:" + event.getTenantId() + ":locations";

        // 2. Define a search center point (Longitude, Latitude)
        Point searchCenter = new Point(77.5946, 12.9716);
        Distance searchRadius = new Distance(5.0, RedisGeoCommands.DistanceUnit.KILOMETERS);
        Circle searchArea = new Circle(searchCenter, searchRadius);

        log.info("Scanning for active delivery partners within a 5KM radius...");

        // 3. Configure Radius Arguments (Using GeoRadiusCommandArgs instead of GeoSearchCommandArgs)
        RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands.GeoRadiusCommandArgs
                .newGeoRadiusArgs()
                .includeDistance()
                .sortAscending()
                .limit(1); // Grab only the single closest driver

        // 4. Query Redis using radius() which is fully supported across all Spring Data versions
        GeoResults<RedisGeoCommands.GeoLocation<String>> closestDrivers =
                redisTemplate.opsForGeo().radius(redisKey, searchArea, args);

        // 5. Evaluate match assignments
        if (closestDrivers != null && !closestDrivers.getContent().isEmpty()) {
            var matchedDriverResult = closestDrivers.getContent().get(0);

            String driverId = matchedDriverResult.getContent().getName();
            double distance = matchedDriverResult.getDistance().getValue();

            log.info("🏆 SUCCESSFUL MATCH FOUND! Assigned Order {} to Driver {} (Distance: {} km)",
                    event.getOrderId(), driverId, String.format("%.2f", distance));

        } else {
            log.warn("⚠️ MATCH FAILURE: No available drivers found within 5KM for Order {}", event.getOrderId());
        }
    }
}