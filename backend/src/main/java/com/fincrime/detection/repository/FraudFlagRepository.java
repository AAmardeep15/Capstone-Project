package com.fincrime.detection.repository;

import com.fincrime.detection.entity.FraudFlag;
import com.fincrime.detection.enums.FraudRuleType;
import com.fincrime.detection.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for FraudFlag entity with review and analytics queries.
 */
@Repository
public interface FraudFlagRepository extends JpaRepository<FraudFlag, Long> {

    List<FraudFlag> findByTransactionId(Long transactionId);

    List<FraudFlag> findByRuleType(FraudRuleType ruleType);

    List<FraudFlag> findByReviewed(Boolean reviewed);

    List<FraudFlag> findByRiskLevel(TransactionStatus riskLevel);

    long countByRuleType(FraudRuleType ruleType);

    long countByRiskLevel(TransactionStatus riskLevel);

    /** Count unreviewed flags for admin badge */
    long countByReviewedFalse();

    @Query("SELECT f FROM FraudFlag f ORDER BY f.flaggedAt DESC")
    List<FraudFlag> findAllOrderByFlaggedAtDesc();

    @Query("SELECT f.ruleType, COUNT(f) FROM FraudFlag f GROUP BY f.ruleType")
    List<Object[]> countByRuleTypeGrouped();
}
