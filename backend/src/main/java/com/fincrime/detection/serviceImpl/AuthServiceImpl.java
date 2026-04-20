package com.fincrime.detection.serviceImpl;

import com.fincrime.detection.dto.request.LoginRequest;
import com.fincrime.detection.dto.request.RegisterRequest;
import com.fincrime.detection.dto.response.AuthResponse;
import com.fincrime.detection.entity.User;
import com.fincrime.detection.enums.Role;
import com.fincrime.detection.exception.DuplicateResourceException;
import com.fincrime.detection.repository.UserRepository;
import com.fincrime.detection.security.JwtTokenProvider;
import com.fincrime.detection.service.AuthService;
import com.fincrime.detection.util.AccountUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Handles user registration and login with JWT issuance.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse register(RegisterRequest request) {
        // Guard: duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        // Build and persist user
        User user = User.builder()
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .accountNumber(AccountUtils.generateAccountNumber())
            .location(request.getLocation())
            .latitude(request.getLatitude())
            .longitude(request.getLongitude())
            .phoneNumber(request.getPhoneNumber())
            .role(Role.ROLE_USER)
            .build();

        User savedUser = userRepository.save(user);
        log.info("New user registered: {} ({})", savedUser.getEmail(), savedUser.getAccountNumber());

        String token = jwtTokenProvider.generateToken(savedUser);
        return buildAuthResponse(savedUser, token);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        // Authenticate — throws BadCredentialsException if invalid
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = (User) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(user);
        log.info("User logged in: {}", user.getEmail());

        return buildAuthResponse(user, token);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
            .accessToken(token)
            .tokenType("Bearer")
            .expiresIn(jwtTokenProvider.getExpirationMs())
            .userId(user.getId())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .accountNumber(user.getAccountNumber())
            .role(user.getRole())
            .issuedAt(LocalDateTime.now())
            .build();
    }
}
