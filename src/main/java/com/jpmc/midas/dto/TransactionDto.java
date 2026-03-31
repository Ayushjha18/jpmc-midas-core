package com.jpmc.midas.dto;

import com.jpmc.midas.entity.TransactionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTOs used by the REST layer and Kafka messages.
 * Keeping them as inner records keeps the package tidy.
 */
public final class TransactionDto {

    private TransactionDto() {}

    // ── Inbound ──────────────────────────────────────────────────────────────

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {

        @NotBlank(message = "Sender account is required")
        private String senderAccount;

        @NotBlank(message = "Receiver account is required")
        private String receiverAccount;

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        private BigDecimal amount;

        @NotBlank(message = "Currency is required")
        @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO code")
        private String currency;

        @Size(max = 255)
        private String description;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusUpdateRequest {

        @NotNull(message = "Status is required")
        private TransactionStatus status;
    }

    // ── Outbound ─────────────────────────────────────────────────────────────

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String referenceId;
        private String senderAccount;
        private String receiverAccount;
        private BigDecimal amount;
        private String currency;
        private TransactionStatus status;
        private String description;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    // ── Kafka Event ───────────────────────────────────────────────────────────

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @ToString
    public static class TransactionEvent {
        private String referenceId;
        private String senderAccount;
        private String receiverAccount;
        private BigDecimal amount;
        private String currency;
        private TransactionStatus status;
        private String eventType;   // CREATED | STATUS_CHANGED | ALERT
        private LocalDateTime eventTimestamp;
    }
}
