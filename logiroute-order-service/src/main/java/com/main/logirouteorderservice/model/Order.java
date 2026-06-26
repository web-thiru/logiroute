package com.main.logirouteorderservice.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String destinationAddress;
    private String status; // e.g., CREATED, ALLOCATING, DELIVERED

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;
}