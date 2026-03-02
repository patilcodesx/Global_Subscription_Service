package com.subscriptionBilling.shopcardd.Model.core;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "payment_transactions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_idempotency_key", columnNames = "idempotency_key")
        }
)
@Getter
@Setter
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false)
    private String idempotencyKey;

    @Column(nullable = false)
    private Long subscriptionId;

    @Column(nullable = false)
    private Long projectId;

    @Column(nullable = false)
    private String status; // SUCCESS | FAILED | PENDING

    private LocalDateTime createdAt = LocalDateTime.now();
}