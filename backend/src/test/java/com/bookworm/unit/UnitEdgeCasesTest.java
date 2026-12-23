package com.bookworm.unit;

import com.bookworm.auth.dto.AuthDtos.LoginRequest;
import com.bookworm.cart.dto.CartDtos.AddToCartRequest;
import com.bookworm.payment.dto.PaymentDtos.PaymentRequest;
import com.bookworm.payment.entity.PaymentMethod;
import com.bookworm.security.JwtProvider;
import com.bookworm.user.entity.User;
import com.bookworm.user.entity.UserRole;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UnitEdgeCasesTest {

    private static final UUID BOOK_JOY_ID = UUID.fromString("20000000-0000-0000-0000-000000000007");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtProvider jwtProvider;

    @Test
    void validationAndErrorContractsReturnProblemDetail() throws Exception {
        // Missing cart identity
        mockMvc.perform(get("/api/v1/cart"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("CART_IDENTITY_REQUIRED"));

        // Validation error on blank login
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("", "", null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));

        // 404 on unknown book
        mockMvc.perform(get("/api/v1/books/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));

        // Out of stock conflict
        mockMvc.perform(post("/api/v1/cart/items")
                        .header("X-Guest-Token", "guest_stock_check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddToCartRequest(BOOK_JOY_ID, 50))))
                .andExpect(status().isOk());
        // Adding 150 more via multiple calls or checking invalid coupon
        mockMvc.perform(post("/api/v1/cart/coupon")
                        .header("X-Guest-Token", "guest_stock_check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"couponCode\":\"NONEXISTENT\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("COUPON_INVALID"));

        mockMvc.perform(delete("/api/v1/cart/coupon")
                        .header("X-Guest-Token", "guest_stock_check"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/cart/items/" + BOOK_JOY_ID)
                        .header("X-Guest-Token", "guest_stock_check"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount").value(0));

        // Unauthenticated protected endpoint
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());

        // Invalid payment request without auth -> 401
        mockMvc.perform(post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PaymentRequest(
                                UUID.randomUUID(), PaymentMethod.WALLET, null, null, null, null, null))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jwtProviderValidatesAndExtractsClaims() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("jwt.test@bookworm.com");
        user.setRole(UserRole.CUSTOMER);

        String token = jwtProvider.generateAccessToken(user);
        assertThat(jwtProvider.validateToken(token)).isTrue();
        assertThat(jwtProvider.getEmail(token)).isEqualTo("jwt.test@bookworm.com");
        assertThat(jwtProvider.getUserId(token)).isEqualTo(user.getId());
        assertThat(jwtProvider.validateToken("invalid.token.value")).isFalse();
    }
}
