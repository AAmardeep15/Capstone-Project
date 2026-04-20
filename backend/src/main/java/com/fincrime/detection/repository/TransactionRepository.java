package com.fincrime.detection.repository;

import com.fincrime.detection.entity.Transaction;
import com.fincrime.detection.enums.TransactionStatus;
import com.fincrime.detection.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Transaction entity with fraud-analysis focused queries.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByReferenceId(String referenceId);

    List<Transaction> findBySenderId(Long senderId);

    List<Transaction> findByReceiverId(Long receiverId);

    List<Transaction> findByStatus(TransactionStatus status);

    List<Transaction> findByType(TransactionType type);

    /** Used by rapid-transaction fraud rule to count recent txns from a sender */
    @Query("SELECT t FROM Transaction t WHERE t.sender.id = :senderId " +
           "AND t.timestamp BETWEEN :from AND :to")
    List<Transaction> findBySenderIdAndTimestampBetween(
        @Param("senderId") Long senderId,
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to
    );

    /** Paginated sender transaction history ordered by newest first */
    List<Transaction> findBySenderIdOrderByTimestampDesc(Long senderId);

    /** All flagged (non-NORMAL) transactions for admin dashboard */
    @Query("SELECT t FROM Transaction t WHERE t.status <> 'NORMAL' ORDER BY t.timestamp DESC")
    List<Transaction> findAllSuspiciousTransactions();

    /** Analytics: total transaction amount in period */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.timestamp BETWEEN :from AND :to")
    BigDecimal sumAmountBetween(
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to
    );

    /** Count by status for dashboard analytics */
    long countByStatus(TransactionStatus status);

    /** Count transactions above a threshold amount */
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.amount > :threshold")
    long countHighValueTransactions(@Param("threshold") BigDecimal threshold);

    @Query("SELECT t FROM Transaction t WHERE t.sender.id = :userId OR t.receiver.id = :userId " +
           "ORDER BY t.timestamp DESC")
    List<Transaction> findAllByUserId(@Param("userId") Long userId);

    /** Transactions in a time range, newest first */
    @Query("SELECT t FROM Transaction t WHERE t.timestamp BETWEEN :from AND :to " +
           "ORDER BY t.timestamp DESC")
    List<Transaction> findByTimestampBetween(
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to
    );
}
