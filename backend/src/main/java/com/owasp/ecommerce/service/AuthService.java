package com.owasp.ecommerce.service;

import com.owasp.ecommerce.dto.AuthDto.*;
import com.owasp.ecommerce.exception.BadRequestException;
import com.owasp.ecommerce.model.Role;
import com.owasp.ecommerce.model.User;
import com.owasp.ecommerce.repository.UserRepository;
import com.owasp.ecommerce.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Authentication Service demonstrating OWASP best practices
 * - A04: BCrypt password hashing
 * - A07: Account lockout, strong password policy
 * - A09: Security event logging
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 30;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final AuditLogService auditLogService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // OWASP A04: BCrypt
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .roles(Set.of(Role.CUSTOMER))
                .enabled(true)
                .build();

        user = userRepository.save(user);
        String token = jwtTokenProvider.generateToken(user.getEmail());

        log.info("New user registered: {}", user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }

    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    auditLogService.logLoginFailure(request.getEmail(), httpRequest, "User not found");
                    return new BadCredentialsException("Invalid credentials");
                });

        // OWASP A07: Check if account is locked
        if (!user.isAccountNonLocked()) {
            if (isLockExpired(user)) {
                unlockAccount(user);
            } else {
                auditLogService.logLoginFailure(request.getEmail(), httpRequest, "Account locked");
                throw new LockedException("Account is locked. Try again later.");
            }
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

            // Success - reset failed attempts
            if (user.getFailedLoginAttempts() > 0) {
                userRepository.updateFailedLoginAttempts(request.getEmail(), 0);
            }

            String token = jwtTokenProvider.generateToken(authentication);
            auditLogService.logLoginSuccess(request.getEmail(), httpRequest);

            return AuthResponse.builder()
                    .token(token)
                    .type("Bearer")
                    .userId(user.getId())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .build();

        } catch (BadCredentialsException e) {
            handleFailedLogin(user, httpRequest);
            throw e;
        }
    }

    private void handleFailedLogin(User user, HttpServletRequest httpRequest) {
        int newFailedAttempts = user.getFailedLoginAttempts() + 1;
        userRepository.updateFailedLoginAttempts(user.getEmail(), newFailedAttempts);

        auditLogService.logLoginFailure(user.getEmail(), httpRequest,
                "Bad credentials (attempt " + newFailedAttempts + ")");

        // OWASP A07: Lock account after max attempts
        if (newFailedAttempts >= MAX_FAILED_ATTEMPTS) {
            userRepository.lockUser(user.getEmail(), false, LocalDateTime.now());
            auditLogService.logAccountLocked(user.getEmail(), httpRequest);
            log.warn("Account locked due to {} failed attempts: {}", MAX_FAILED_ATTEMPTS, user.getEmail());
        }
    }

    private boolean isLockExpired(User user) {
        return user.getLockTime() != null &&
                user.getLockTime().plusMinutes(LOCK_DURATION_MINUTES).isBefore(LocalDateTime.now());
    }

    private void unlockAccount(User user) {
        userRepository.lockUser(user.getEmail(), true, null);
        userRepository.updateFailedLoginAttempts(user.getEmail(), 0);
        log.info("Account unlocked after lock duration: {}", user.getEmail());
    }

    public UserProfileResponse getCurrentUser(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .address(user.getAddress())
                .build();
    }
}
