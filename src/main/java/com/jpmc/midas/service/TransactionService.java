package com.jpmc.midas.service;

import com.jpmc.midas.dto.TransactionDto;
import com.jpmc.midas.entity.Transaction;
import com.jpmc.midas.entity.TransactionStatus;
import com.jpmc.midas.exception.ResourceNotFoundException;
import com.jpmc.midas.exception.DuplicateTransactionException;
import com.jpmc.midas.kafka.TransactionProducer;
import com.jpmc.midas.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Core business-logic service for transaction management.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Persisting transactions to H2 via JPA</li>
 *   <li>Publishing Kafka events on lifecycle changes</li>
 *   <li>Flagging high-value transactions for compliance review</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransactionService {

    /** Transactions above this threshold trigger an alert event. */
    private static final BigDecimal HIGH_VALUE_THRESHOLD = new BigDecimal("10000.00");

    private final TransactionRepository transactionRepository;
    private final TransactionProducer transactionProducer;

    // ── Create ────────────────────────────────────────────────────────────────

    /**
     * Creates a new transaction, persists it, and publishes a Kafka CREATED event.
     *
     * @param request inbound creation request
     * @return the persisted transaction as a response DTO
     * @throws DuplicateTransactionException if a transaction with the same reference already exists
     */
    @Transactional
    public TransactionDto.Response createTransaction(TransactionDto.CreateRequest request) {
        String referenceId = UUID.randomUUID().toString();

        // Guard against duplicate submissions
        transactionRepository.findByReferenceId(referenceId).ifPresent(t -> {
            throw new DuplicateTransactionException("Duplicate referenceId: " + referenceId);
        });

        Transaction transaction = Transaction.builder()
                .referenceId(referenceId)
                .senderAccount(request.getSenderAccount())
                .receiverAccount(request.getReceiverAccount())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .description(request.getDescription())
                .status(TransactionStatus.PENDING)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transaction created: referenceId={} amount={} {}", referenceId,
                request.getAmount(), request.getCurrency());

        // Publish event to Kafka
        transactionProducer.publishTransactionEvent(toEvent(saved, "CREATED"));

        // Flag high-value transfers for compliance
        if (saved.getAmount().compareTo(HIGH_VALUE_THRESHOLD) >= 0) {
            log.warn("High-value transaction detected: referenceId={} amount={}",
                    referenceId, saved.getAmount());
            transactionProducer.publishAlertEvent(toEvent(saved, "ALERT"));
        }

        return toResponse(saved);
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    public TransactionDto.Response getById(Long id) {
        return toResponse(findById(id));
    }

    public TransactionDto.Response getByReferenceId(String referenceId) {
        return toResponse(transactionRepository.findByReferenceId(referenceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction not found for referenceId: " + referenceId)));
    }

    public List<TransactionDto.Response> getAll() {
        return transactionRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<TransactionDto.Response> getBySender(String senderAccount) {
        return transactionRepository.findBySenderAccount(senderAccount).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<TransactionDto.Response> getByStatus(TransactionStatus status) {
        return transactionRepository.findByStatus(status).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Update ────────────────────────────────────────────────────────────────

    /**
     * Updates the status of an existing transaction and publishes a STATUS_CHANGED event.
     */
    @Transactional
    public TransactionDto.Response updateStatus(Long id, TransactionStatus newStatus) {
        Transaction transaction = findById(id);
        TransactionStatus previous = transaction.getStatus();
        transaction.setStatus(newStatus);
        Transaction updated = transactionRepository.save(transaction);

        log.info("Transaction {} status changed: {} → {}", updated.getReferenceId(), previous, newStatus);

        transactionProducer.publishTransactionEvent(toEvent(updated, "STATUS_CHANGED"));
        return toResponse(updated);
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    @Transactional
    public void deleteTransaction(Long id) {
        Transaction transaction = findById(id);
        transactionRepository.delete(transaction);
        log.info("Transaction {} deleted", transaction.getReferenceId());
    }

    // ── Analytics ─────────────────────────────────────────────────────────────

    public BigDecimal getTotalCompletedAmount(String senderAccount) {
        return transactionRepository.sumCompletedAmountBySender(senderAccount);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Transaction findById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
    }

    private TransactionDto.Response toResponse(Transaction t) {
        return TransactionDto.Response.builder()
                .id(t.getId())
                .referenceId(t.getReferenceId())
                .senderAccount(t.getSenderAccount())
                .receiverAccount(t.getReceiverAccount())
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .status(t.getStatus())
                .description(t.getDescription())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }

    private TransactionDto.TransactionEvent toEvent(Transaction t, String eventType) {
        return TransactionDto.TransactionEvent.builder()
                .referenceId(t.getReferenceId())
                .senderAccount(t.getSenderAccount())
                .receiverAccount(t.getReceiverAccount())
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .status(t.getStatus())
                .eventType(eventType)
                .build();
    }
}
