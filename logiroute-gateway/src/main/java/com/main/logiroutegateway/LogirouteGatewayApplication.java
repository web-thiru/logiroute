package com.main.logiroutegateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LogirouteGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(LogirouteGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("logiroute-order", r -> r.path("/api/v1/orders/**")
                        .filters(f -> f.addRequestHeader("X-Gateway-Custom-Header", "WebFluxGateway"))
                        .uri("http://localhost:8082"))
                .route("fallback_route", r -> r.path("/")
                        .uri("https://google.com"))
                .build();
    }

}


