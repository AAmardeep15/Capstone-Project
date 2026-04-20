package com.fincrime.detection.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Stores account numbers that are manually blacklisted by admins.
 * Any transaction involving a blacklisted account triggers HIGH_RISK.
 */
@Entity
@Table(name = "blacklisted_accounts", indexes = {
    @Index(name = "idx_account_number", columnList = "accountNumber", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlacklistedAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String accountNumber;

    @Column(length = 512)
    private String reason;

    /** Admin who blacklisted this account */
    @Column(length = 100)
    private String blacklistedBy;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime blacklistedAt;
}
