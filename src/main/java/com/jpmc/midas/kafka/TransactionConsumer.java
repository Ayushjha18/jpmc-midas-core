package com.jpmc.midas.kafka;

import com.jpmc.midas.dto.TransactionDto;
import com.jpmc.midas.entity.Transaction;
import com.jpmc.midas.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kafka consumer that processes events from {@code midas.transaction} and
 * {@code midas.alert} topics.
 *
 * <p>On receiving a {@code STATUS_CHANGED} event the consumer updates the
 * corresponding database record so the system stays eventually consistent.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionConsumer {

    private final TransactionRepository transactionRepository;

    /**
     * Listens on the {@code midas.transaction} topic.
     * Processes CREATED and STATUS_CHANGED events.
     */
    @KafkaListener(
            topics = "${midas.kafka.topics.transaction}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void consumeTransactionEvent(
            @Payload TransactionDto.TransactionEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Consumed event type={} referenceId={} partition={} offset={}",
                event.getEventType(), event.getReferenceId(), partition, offset);

        switch (event.getEventType()) {
            case "CREATED" -> handleCreated(event);
            case "STATUS_CHANGED" -> handleStatusChanged(event);
            default -> log.warn("Unknown event type: {}", event.getEventType());
        }
    }

    /**
     * Listens on the {@code midas.alert} topic for high-value transaction alerts.
     */
    @KafkaListener(
            topics = "${midas.kafka.topics.alert}",
            groupId = "${spring.kafka.consumer.group-id}-alert",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeAlertEvent(@Payload TransactionDto.TransactionEvent event) {
        log.warn("⚠ HIGH-VALUE ALERT received – referenceId={} amount={} {}",
                event.getReferenceId(), event.getAmount(), event.getCurrency());
        // In production this would trigger notifications, compliance checks, etc.
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private void handleCreated(TransactionDto.TransactionEvent event) {
        boolean exists = transactionRepository.findByReferenceId(event.getReferenceId()).isPresent();
        if (exists) {
            log.debug("Transaction {} already persisted – skipping duplicate CREATED event",
                    event.getReferenceId());
            return;
        }
        log.info("CREATED event acknowledged for referenceId={}", event.getReferenceId());
    }

    private void handleStatusChanged(TransactionDto.TransactionEvent event) {
        transactionRepository.findByReferenceId(event.getReferenceId()).ifPresentOrElse(
                tx -> {
                    tx.setStatus(event.getStatus());
                    transactionRepository.save(tx);
                    log.info("Updated status for referenceId={} → {}", tx.getReferenceId(), tx.getStatus());
                },
                () -> log.error("STATUS_CHANGED event received for unknown referenceId={}",
                        event.getReferenceId())
        );
    }
}
