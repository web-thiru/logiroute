package com.main.logiroutedriverservice.handler;

import tools.jackson.databind.ObjectMapper;
import com.main.logiroutedriverservice.dto.LocationPing;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.connection.RedisGeoCommands.GeoLocation;
import org.springframework.data.geo.Point;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
@RequiredArgsConstructor
@Slf4j
public class DriverLocationWebSocketHandler extends TextWebSocketHandler {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper; // Auto-wired Jackson mapper engine

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            // 1. Parse incoming WebSocket Text payload string into our DTO
            String payload = message.getPayload();
            LocationPing ping = objectMapper.readValue(payload, LocationPing.class);

            // 2. Structuring isolated Geospatial keys per tenant: drivers:{tenantId}:locations
            String redisKey = "drivers:" + ping.tenantId() + ":locations";

            // 3. Persist to Redis using high-speed Geospatial indexes (GEOADD)
            // Note: Redis expectations layout order is: Point(longitude, latitude)
            redisTemplate.opsForGeo().add(
                    redisKey,
                    new Point(ping.longitude(), ping.latitude()),
                    ping.driverId()
            );

            log.info("Ingested metrics -> Tenant: {}, Driver: {} [Lat: {}, Lng: {}]",
                    ping.tenantId(), ping.driverId(), ping.latitude(), ping.longitude());

        } catch (Exception e) {
            log.error("Failed parsing message frame on pipeline stream loop", e);
        }
    }
}
