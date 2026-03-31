package com.jpmc.midas.repository;

import com.jpmc.midas.entity.Transaction;
import com.jpmc.midas.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Transaction} records in H2.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByReferenceId(String referenceId);

    List<Transaction> findBySenderAccount(String senderAccount);

    List<Transaction> findByReceiverAccount(String receiverAccount);

    List<Transaction> findByStatus(TransactionStatus status);

    List<Transaction> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.senderAccount = :account AND t.status = 'COMPLETED'")
    BigDecimal sumCompletedAmountBySender(String account);

    @Query("SELECT t FROM Transaction t WHERE t.amount >= :threshold AND t.status = 'PENDING'")
    List<Transaction> findLargePendingTransactions(BigDecimal threshold);
}
