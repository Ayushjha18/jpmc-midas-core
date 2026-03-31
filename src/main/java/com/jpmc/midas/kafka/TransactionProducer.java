package com.jpmc.midas.kafka;

import com.jpmc.midas.dto.TransactionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

/**
 * Kafka producer responsible for publishing transaction events to the broker.
 *
 * <p>Each event carries a {@code referenceId} as the Kafka message key so that
 * all events for the same transaction land in the same partition (ordering guarantee).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionProducer {

    private final KafkaTemplate<String, TransactionDto.TransactionEvent> kafkaTemplate;

    @Value("${midas.kafka.topics.transaction}")
    private String transactionTopic;

    @Value("${midas.kafka.topics.alert}")
    private String alertTopic;

    /**
     * Publishes a transaction event to {@code midas.transaction}.
     *
     * @param event the event to publish
     */
    public void publishTransactionEvent(TransactionDto.TransactionEvent event) {
        event.setEventTimestamp(LocalDateTime.now());

        CompletableFuture<SendResult<String, TransactionDto.TransactionEvent>> future =
                kafkaTemplate.send(transactionTopic, event.getReferenceId(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Published event [{}] to topic={} partition={} offset={}",
                        event.getEventType(),
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish event [{}] for referenceId={}: {}",
                        event.getEventType(), event.getReferenceId(), ex.getMessage(), ex);
            }
        });
    }

    /**
     * Publishes a high-value alert event to {@code midas.alert}.
     *
     * @param event the alert event
     */
    public void publishAlertEvent(TransactionDto.TransactionEvent event) {
        event.setEventTimestamp(LocalDateTime.now());
        event.setEventType("ALERT");

        CompletableFuture<SendResult<String, TransactionDto.TransactionEvent>> future =
                kafkaTemplate.send(alertTopic, event.getReferenceId(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.warn("ALERT published for referenceId={} amount={}",
                        event.getReferenceId(), event.getAmount());
            } else {
                log.error("Failed to publish alert for referenceId={}: {}",
                        event.getReferenceId(), ex.getMessage(), ex);
            }
        });
    }
}
