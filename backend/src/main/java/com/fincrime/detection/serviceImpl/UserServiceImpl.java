package com.fincrime.detection.serviceImpl;

import com.fincrime.detection.dto.request.UpdateUserRequest;
import com.fincrime.detection.dto.response.UserResponse;
import com.fincrime.detection.entity.User;
import com.fincrime.detection.exception.DuplicateResourceException;
import com.fincrime.detection.exception.ResourceNotFoundException;
import com.fincrime.detection.repository.UserRepository;
import com.fincrime.detection.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * User CRUD operations with blacklist management.
 * Also implements UserDetailsService for Spring Security.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;

    // ─── UserDetailsService ───────────────────────────────────────────────────

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    // ─── Read Operations ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return toResponse(findUserById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        return getUserByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> searchUsers(String query) {
        return userRepository.searchUsers(query).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    // ─── Write Operations ─────────────────────────────────────────────────────

    @Override
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findUserById(id);

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getLocation() != null) user.setLocation(request.getLocation());
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());
        if (request.getLatitude() != null) user.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) user.setLongitude(request.getLongitude());

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("Email already in use: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        User updated = userRepository.save(user);
        log.info("User updated: {}", updated.getEmail());
        return toResponse(updated);
    }

    @Override
    public void deleteUser(Long id) {
        User user = findUserById(id);
        user.setActive(false);  // soft delete
        userRepository.save(user);
        log.info("User soft-deleted: {}", user.getEmail());
    }

    @Override
    public void blacklistUser(Long id, boolean blacklisted) {
        User user = findUserById(id);
        user.setBlacklisted(blacklisted);
        userRepository.save(user);
        log.info("User {} blacklist status set to: {}", user.getAccountNumber(), blacklisted);
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private User findUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .fullName(user.getFullName())
            .email(user.getEmail())
            .accountNumber(user.getAccountNumber())
            .location(user.getLocation())
            .phoneNumber(user.getPhoneNumber())
            .latitude(user.getLatitude())
            .longitude(user.getLongitude())
            .role(user.getRole())
            .blacklisted(user.getBlacklisted())
            .active(user.getActive())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }
}
