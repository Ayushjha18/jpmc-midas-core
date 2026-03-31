package com.jpmc.midas.controller;

import com.jpmc.midas.dto.TransactionDto;
import com.jpmc.midas.entity.TransactionStatus;
import com.jpmc.midas.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST controller exposing the Midas transaction API.
 *
 * <p>Base path: {@code /api/v1/transactions}
 *
 * <pre>
 * POST   /api/v1/transactions               – submit a new transaction
 * GET    /api/v1/transactions               – list all transactions
 * GET    /api/v1/transactions/{id}          – fetch by primary key
 * GET    /api/v1/transactions/ref/{refId}   – fetch by reference ID
 * GET    /api/v1/transactions/sender/{acct} – list by sender account
 * GET    /api/v1/transactions/status/{s}    – list by status
 * PATCH  /api/v1/transactions/{id}/status   – update transaction status
 * DELETE /api/v1/transactions/{id}          – delete a transaction
 * GET    /api/v1/transactions/analytics/total-sent/{acct} – sum completed by sender
 * </pre>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // ── POST /api/v1/transactions ─────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<TransactionDto.Response> createTransaction(
            @Valid @RequestBody TransactionDto.CreateRequest request) {

        log.info("POST /api/v1/transactions – sender={} amount={} {}",
                request.getSenderAccount(), request.getAmount(), request.getCurrency());

        TransactionDto.Response response = transactionService.createTransaction(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── GET /api/v1/transactions ──────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<TransactionDto.Response>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAll());
    }

    // ── GET /api/v1/transactions/{id} ─────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<TransactionDto.Response> getTransactionById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getById(id));
    }

    // ── GET /api/v1/transactions/ref/{referenceId} ────────────────────────────

    @GetMapping("/ref/{referenceId}")
    public ResponseEntity<TransactionDto.Response> getByReferenceId(
            @PathVariable String referenceId) {
        return ResponseEntity.ok(transactionService.getByReferenceId(referenceId));
    }

    // ── GET /api/v1/transactions/sender/{senderAccount} ──────────────────────

    @GetMapping("/sender/{senderAccount}")
    public ResponseEntity<List<TransactionDto.Response>> getBySender(
            @PathVariable String senderAccount) {
        return ResponseEntity.ok(transactionService.getBySender(senderAccount));
    }

    // ── GET /api/v1/transactions/status/{status} ──────────────────────────────

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TransactionDto.Response>> getByStatus(
            @PathVariable TransactionStatus status) {
        return ResponseEntity.ok(transactionService.getByStatus(status));
    }

    // ── PATCH /api/v1/transactions/{id}/status ────────────────────────────────

    @PatchMapping("/{id}/status")
    public ResponseEntity<TransactionDto.Response> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody TransactionDto.StatusUpdateRequest request) {

        log.info("PATCH /api/v1/transactions/{}/status – newStatus={}", id, request.getStatus());
        return ResponseEntity.ok(transactionService.updateStatus(id, request.getStatus()));
    }

    // ── DELETE /api/v1/transactions/{id} ──────────────────────────────────────

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    // ── GET /api/v1/transactions/analytics/total-sent/{account} ──────────────

    @GetMapping("/analytics/total-sent/{account}")
    public ResponseEntity<BigDecimal> getTotalSent(@PathVariable String account) {
        return ResponseEntity.ok(transactionService.getTotalCompletedAmount(account));
    }
}
