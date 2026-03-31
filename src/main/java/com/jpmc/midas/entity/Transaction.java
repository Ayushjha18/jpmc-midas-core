package com.jpmc.midas.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JPA entity representing a financial transaction stored in H2.
 */
@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique reference identifier (e.g. UUID from the originating system). */
    @Column(name = "reference_id", unique = true, nullable = false, length = 64)
    @NotBlank
    private String referenceId;

    /** Account the funds are debited from. */
    @Column(name = "sender_account", nullable = false, length = 32)
    @NotBlank
    private String senderAccount;

    /** Account the funds are credited to. */
    @Column(name = "receiver_account", nullable = false, length = 32)
    @NotBlank
    private String receiverAccount;

    /** Transfer amount. Must be positive. */
    @Column(nullable = false, precision = 19, scale = 4)
    @NotNull
    @Positive
    private BigDecimal amount;

    /** ISO-4217 currency code (e.g. USD, GBP). */
    @Column(nullable = false, length = 3)
    @NotBlank
    private String currency;

    /** Current status of the transaction lifecycle. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TransactionStatus status = TransactionStatus.PENDING;

    /** Optional human-readable description. */
    @Column(length = 255)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
