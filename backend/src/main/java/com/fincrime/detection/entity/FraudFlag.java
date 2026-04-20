package com.fincrime.detection.entity;

import com.fincrime.detection.enums.FraudRuleType;
import com.fincrime.detection.enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Records a specific fraud rule violation detected on a transaction.
 * A single transaction may have multiple FraudFlags (one per violated rule).
 */
@Entity
@Table(name = "fraud_flags", indexes = {
    @Index(name = "idx_transaction_id", columnList = "transaction_id"),
    @Index(name = "idx_rule_type", columnList = "ruleType")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FraudFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The fraud rule that triggered this flag */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FraudRuleType ruleType;

    /** Human-readable description of why the flag was raised */
    @Column(nullable = false, length = 512)
    private String description;

    /** Risk level assigned when this flag was raised */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus riskLevel;

    /** Whether a human analyst has reviewed this flag */
    @Column(nullable = false)
    @Builder.Default
    private Boolean reviewed = false;

    /** Analyst notes after review */
    @Column(length = 1024)
    private String reviewNotes;

    @Column
    private LocalDateTime reviewedAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime flaggedAt;

    // ─── Relationship ─────────────────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;
}
