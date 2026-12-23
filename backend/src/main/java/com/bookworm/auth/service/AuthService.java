package com.bookworm.auth.service;

import com.bookworm.auth.dto.AuthDtos.AuthResponse;
import com.bookworm.auth.dto.AuthDtos.ForgotPasswordRequest;
import com.bookworm.auth.dto.AuthDtos.GuestSessionResponse;
import com.bookworm.auth.dto.AuthDtos.LoginRequest;
import com.bookworm.auth.dto.AuthDtos.RefreshTokenRequest;
import com.bookworm.auth.dto.AuthDtos.RegisterRequest;
import com.bookworm.cart.service.CartService;
import com.bookworm.common.dto.MessageResponse;
import com.bookworm.common.exception.ConflictException;
import com.bookworm.common.exception.UnauthorizedException;
import com.bookworm.security.JwtProvider;
import com.bookworm.user.entity.User;
import com.bookworm.user.entity.UserRole;
import com.bookworm.user.mapper.UserMapper;
import com.bookworm.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final UserMapper userMapper;
    private final CartService cartService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new ConflictException("EMAIL_ALREADY_EXISTS", "An account with this email already exists");
        }
        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.CUSTOMER);
        user.setGiftPoints(100); // Welcome bonus points
        user.setActive(true);

        User saved = userRepository.save(user);
        cartService.mergeGuestCartIntoUser(request.guestToken(), saved.getId());
        log.info("Registered new customer {}", saved.getEmail());
        return buildAuthResponse(saved);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailOrPhone(request.identifier().trim())
                .orElseThrow(() -> new UnauthorizedException("INVALID_CREDENTIALS", "Invalid email/phone or password"));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("INVALID_CREDENTIALS", "Invalid email/phone or password");
        }

        cartService.mergeGuestCartIntoUser(request.guestToken(), user.getId());
        log.info("User {} authenticated successfully", user.getEmail());
        return buildAuthResponse(user);
    }

    public GuestSessionResponse createGuestSession() {
        String guestToken = "guest_" + UUID.randomUUID();
        return new GuestSessionResponse(guestToken, UserRole.GUEST, OffsetDateTime.now().plusDays(7));
    }

    @Transactional(readOnly = true)
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmailIgnoreCase(request.email().trim())
                .ifPresent(user -> log.info("Password reset requested for {}", user.getEmail()));
        return new MessageResponse("If an account exists for that email, password reset instructions have been sent.");
    }

    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshTokenRequest request) {
        if (!jwtProvider.validateToken(request.refreshToken())) {
            throw new UnauthorizedException("INVALID_TOKEN", "Refresh token is invalid or expired");
        }
        String email = jwtProvider.getEmail(request.refreshToken());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("INVALID_TOKEN", "User no longer exists"));
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtProvider.generateAccessToken(user);
        String refreshToken = jwtProvider.generateRefreshToken(user);
        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtProvider.getAccessExpirationSeconds(),
                userMapper.toProfileResponse(user)
        );
    }
}
