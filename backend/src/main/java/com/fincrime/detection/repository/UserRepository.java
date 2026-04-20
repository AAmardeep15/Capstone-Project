package com.fincrime.detection.repository;

import com.fincrime.detection.entity.User;
import com.fincrime.detection.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for User entity CRUD and custom finder methods.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByAccountNumber(String accountNumber);

    boolean existsByEmail(String email);

    boolean existsByAccountNumber(String accountNumber);

    List<User> findByRole(Role role);

    List<User> findByBlacklisted(Boolean blacklisted);

    List<User> findByActive(Boolean active);

    @Query("SELECT u FROM User u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%',:query,'%')) " +
           "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%',:query,'%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%',:query,'%')) " +
           "OR u.accountNumber LIKE CONCAT('%',:query,'%')")
    List<User> searchUsers(@Param("query") String query);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") Role role);
}
