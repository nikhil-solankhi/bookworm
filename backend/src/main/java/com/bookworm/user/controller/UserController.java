package com.bookworm.user.controller;

import com.bookworm.security.UserPrincipal;
import com.bookworm.user.dto.UserDtos.AddressRequest;
import com.bookworm.user.dto.UserDtos.AddressResponse;
import com.bookworm.user.dto.UserDtos.UpdateProfileRequest;
import com.bookworm.user.dto.UserDtos.UserProfileResponse;
import com.bookworm.user.dto.UserDtos.WalletResponse;
import com.bookworm.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Profile, saved delivery addresses, and gift points wallet")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile")
    public UserProfileResponse getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return userService.getProfile(principal.getId());
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public UserProfileResponse updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(principal.getId(), request);
    }

    @GetMapping("/me/addresses")
    @Operation(summary = "List saved delivery addresses")
    public List<AddressResponse> getAddresses(@AuthenticationPrincipal UserPrincipal principal) {
        return userService.getAddresses(principal.getId());
    }

    @PostMapping("/me/addresses")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a new delivery address")
    public AddressResponse addAddress(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddressRequest request) {
        return userService.addAddress(principal.getId(), request);
    }

    @DeleteMapping("/me/addresses/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a saved delivery address")
    public void deleteAddress(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID addressId) {
        userService.deleteAddress(principal.getId(), addressId);
    }

    @GetMapping("/me/wallet")
    @Operation(summary = "Get gift points balance and wallet transaction history")
    public WalletResponse getWallet(@AuthenticationPrincipal UserPrincipal principal) {
        return userService.getWallet(principal.getId());
    }
}
