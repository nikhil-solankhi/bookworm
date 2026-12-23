package com.bookworm.auth.controller;

import com.bookworm.auth.dto.AuthDtos.AuthResponse;
import com.bookworm.auth.dto.AuthDtos.ForgotPasswordRequest;
import com.bookworm.auth.dto.AuthDtos.GuestSessionResponse;
import com.bookworm.auth.dto.AuthDtos.LoginRequest;
import com.bookworm.auth.dto.AuthDtos.RefreshTokenRequest;
import com.bookworm.auth.dto.AuthDtos.RegisterRequest;
import com.bookworm.auth.service.AuthService;
import com.bookworm.common.dto.MessageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Registration, login, guest sessions, token refresh, password recovery")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new customer account")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate with email or phone and password")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/guest")
    @Operation(summary = "Create an anonymous guest browsing/cart token")
    public GuestSessionResponse createGuestSession() {
        return authService.createGuestSession();
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset instructions")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh JWT access token")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request);
    }
}
