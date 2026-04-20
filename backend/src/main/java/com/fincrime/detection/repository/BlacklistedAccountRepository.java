package com.fincrime.detection.repository;

import com.fincrime.detection.entity.BlacklistedAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for BlacklistedAccount management.
 */
@Repository
public interface BlacklistedAccountRepository extends JpaRepository<BlacklistedAccount, Long> {

    Optional<BlacklistedAccount> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumberAndActiveTrue(String accountNumber);

    java.util.List<BlacklistedAccount> findByActiveTrue();
}
