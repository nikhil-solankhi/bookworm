package com.bookworm;

import com.bookworm.auth.dto.AuthDtos.AuthResponse;
import com.bookworm.auth.dto.AuthDtos.ForgotPasswordRequest;
import com.bookworm.auth.dto.AuthDtos.LoginRequest;
import com.bookworm.auth.dto.AuthDtos.RefreshTokenRequest;
import com.bookworm.auth.dto.AuthDtos.RegisterRequest;
import com.bookworm.cart.dto.CartDtos.AddToCartRequest;
import com.bookworm.cart.dto.CartDtos.ApplyCouponRequest;
import com.bookworm.cart.dto.CartDtos.UpdateCartItemRequest;
import com.bookworm.catalog.dto.CatalogDtos.AuthorRequest;
import com.bookworm.catalog.dto.CatalogDtos.BookCreateRequest;
import com.bookworm.catalog.dto.CatalogDtos.CategoryRequest;
import com.bookworm.catalog.dto.CatalogDtos.PublisherRequest;
import com.bookworm.catalog.entity.BookFormat;
import com.bookworm.coupon.dto.CouponDtos.CouponValidateRequest;
import com.bookworm.coupon.dto.CouponDtos.CreateCouponRequest;
import com.bookworm.coupon.entity.DiscountType;
import com.bookworm.engagement.dto.EngagementDtos.CreateReviewRequest;
import com.bookworm.engagement.dto.EngagementDtos.WishlistItemRequest;
import com.bookworm.order.dto.OrderDtos.CancelOrderRequest;
import com.bookworm.order.dto.OrderDtos.CheckoutRequest;
import com.bookworm.order.entity.Order;
import com.bookworm.order.repository.OrderRepository;
import com.bookworm.payment.dto.PaymentDtos.PaymentRequest;
import com.bookworm.payment.dto.PaymentDtos.RefundRequest;
import com.bookworm.payment.entity.PaymentMethod;
import com.bookworm.shipping.dto.ShippingDtos.ShippingQuoteRequest;
import com.bookworm.shipping.dto.ShippingDtos.UpdateShipmentStatusRequest;
import com.bookworm.shipping.entity.ShipmentStatus;
import com.bookworm.user.dto.UserDtos.AddressRequest;
import com.bookworm.user.dto.UserDtos.UpdateProfileRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookwormEndToEndIntegrationTest {

    private static final UUID BOOK_JOY_ID = UUID.fromString("20000000-0000-0000-0000-000000000007");
    private static final UUID BOOK_FOCUS_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final UUID AUTHOR_DANIEL_ID = UUID.fromString("30000000-0000-0000-0000-000000000007");
    private static final UUID PUBLISHER_ABC_ID = UUID.fromString("40000000-0000-0000-0000-000000000001");
    private static final UUID CATEGORY_SELF_HELP_ID = UUID.fromString("10000000-0000-0000-0000-000000000007");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void fullCustomerAndAdminJourneySucceeds() throws Exception {
        // 1. Guest session & guest cart
        MvcResult guestRes = mockMvc.perform(post("/api/v1/auth/guest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("GUEST"))
                .andReturn();
        String guestToken = objectMapper.readTree(guestRes.getResponse().getContentAsString()).get("guestToken").asText();

        mockMvc.perform(post("/api/v1/cart/items")
                        .header("X-Guest-Token", guestToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddToCartRequest(BOOK_JOY_ID, 2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount").value(2));

        mockMvc.perform(patch("/api/v1/cart/items/" + BOOK_JOY_ID)
                        .header("X-Guest-Token", guestToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateCartItemRequest(1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount").value(1));

        // 2. Register new customer with guestToken -> merges cart
        String uniqueEmail = "reader." + UUID.randomUUID().toString().substring(0, 6) + "@bookworm.com";
        RegisterRequest regReq = new RegisterRequest("Aarav", "Mehta", uniqueEmail, "+919911223344", "SecretPass@1", guestToken);
        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.email").value(uniqueEmail))
                .andExpect(jsonPath("$.user.giftPoints").value(100))
                .andReturn();
        AuthResponse auth = objectMapper.readValue(regRes.getResponse().getContentAsString(), AuthResponse.class);
        String customerToken = auth.accessToken();

        // Duplicate email returns 409
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regReq)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("EMAIL_ALREADY_EXISTS"));

        // Refresh & Forgot Password & Invalid Login
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(auth.refreshToken()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ForgotPasswordRequest(uniqueEmail))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(uniqueEmail, "WrongPass", null))))
                .andExpect(status().isUnauthorized());

        // 3. Profile, Saved Addresses, Wallet
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(uniqueEmail));

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateProfileRequest("Aarav", "Sharma", "+919911223344"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Sharma"));

        AddressRequest addrReq = new AddressRequest("Aarav", "Sharma", uniqueEmail, "+919911223344",
                "12 MG Road", "Bengaluru", "Karnataka", "560001", "India", true);
        MvcResult addrRes = mockMvc.perform(post("/api/v1/users/me/addresses")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addrReq)))
                .andExpect(status().isCreated())
                .andReturn();
        UUID savedAddressId = UUID.fromString(objectMapper.readTree(addrRes.getResponse().getContentAsString()).get("id").asText());

        mockMvc.perform(get("/api/v1/users/me/addresses")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/users/me/wallet")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.giftPoints").value(100));

        // 4. Catalog browsing, filtering, search, authors, publishers
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(15))));

        mockMvc.perform(get("/api/v1/authors").param("q", "Daniel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThan(0))));

        mockMvc.perform(get("/api/v1/authors/" + AUTHOR_DANIEL_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Daniel Reed"));

        mockMvc.perform(get("/api/v1/publishers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThan(0))));

        mockMvc.perform(get("/api/v1/publishers/" + PUBLISHER_ABC_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("ABC Publishers"));

        mockMvc.perform(get("/api/v1/books")
                        .param("section", "RECOMMENDED")
                        .param("format", "PAPERBACK")
                        .param("sortBy", "price")
                        .param("sortDir", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThan(0))));

        mockMvc.perform(get("/api/v1/books/" + BOOK_JOY_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Joy of Minimalism"));

        mockMvc.perform(get("/api/v1/books/" + BOOK_JOY_ID + "/related"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))));

        mockMvc.perform(get("/api/v1/search").param("q", "Minimalism"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Joy of Minimalism"));

        mockMvc.perform(get("/api/v1/recommendations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))));

        // 5. Wishlist & Reviews
        mockMvc.perform(post("/api/v1/wishlist/items")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WishlistItemRequest(BOOK_FOCUS_ID))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)));

        mockMvc.perform(get("/api/v1/wishlist")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)));

        mockMvc.perform(post("/api/v1/wishlist/items/" + BOOK_FOCUS_ID + "/move-to-cart")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount").value(2));

        MvcResult revRes = mockMvc.perform(post("/api/v1/books/" + BOOK_JOY_ID + "/reviews")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateReviewRequest(5, "Very helpful and calming read!"))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID reviewId = UUID.fromString(objectMapper.readTree(revRes.getResponse().getContentAsString()).get("id").asText());

        mockMvc.perform(get("/api/v1/books/" + BOOK_JOY_ID + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThan(0))));

        mockMvc.perform(delete("/api/v1/reviews/" + reviewId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isNoContent());

        // 6. Coupons, Shipping Quote, Cart Coupon
        mockMvc.perform(get("/api/v1/coupons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))));

        mockMvc.perform(post("/api/v1/coupons/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CouponValidateRequest("BOOK100", BigDecimal.valueOf(500)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true));

        mockMvc.perform(post("/api/v1/shipping/quote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ShippingQuoteRequest("560001", BigDecimal.valueOf(500)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.formattedDeliveryDate").isNotEmpty());

        mockMvc.perform(post("/api/v1/cart/coupon")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApplyCouponRequest("BOOK100"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appliedCouponCode").value("BOOK100"))
                .andExpect(jsonPath("$.discountAmount").value(100.0));

        // 7. Checkout + Payment (UPI) + Track + 48h Cancel
        CheckoutRequest checkoutReq = new CheckoutRequest(savedAddressId, null, "BOOK100", 50);
        MvcResult orderRes = mockMvc.perform(post("/api/v1/orders/checkout")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(checkoutReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andExpect(jsonPath("$.canCancel").value(true))
                .andReturn();
        UUID orderId = UUID.fromString(objectMapper.readTree(orderRes.getResponse().getContentAsString()).get("id").asText());

        mockMvc.perform(post("/api/v1/payments")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PaymentRequest(orderId, PaymentMethod.UPI, null, null, null, null, "aarav@upi"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCEEDED"));

        mockMvc.perform(get("/api/v1/payments/order/" + orderId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maskedAccount").value("aarav@upi"));

        MvcResult shipRes = mockMvc.perform(get("/api/v1/shipping/orders/" + orderId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LABEL_CREATED"))
                .andReturn();
        UUID shipmentId = UUID.fromString(objectMapper.readTree(shipRes.getResponse().getContentAsString()).get("id").asText());

        mockMvc.perform(get("/api/v1/recommendations")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/orders")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        mockMvc.perform(get("/api/v1/orders/" + orderId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // Cancel within 48h -> refunded
        mockMvc.perform(post("/api/v1/orders/" + orderId + "/cancel")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CancelOrderRequest("Ordered wrong edition"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REFUNDED"));

        // Buy it again -> checkout -> Card payment -> Admin marks Delivered -> Return
        mockMvc.perform(post("/api/v1/orders/" + orderId + "/buy-again")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount").value(2));

        MvcResult secondOrderRes = mockMvc.perform(post("/api/v1/orders/checkout")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CheckoutRequest(null, addrReq, null, 0))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID secondOrderId = UUID.fromString(objectMapper.readTree(secondOrderRes.getResponse().getContentAsString()).get("id").asText());

        MvcResult cardPayRes = mockMvc.perform(post("/api/v1/payments")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PaymentRequest(
                                secondOrderId, PaymentMethod.CREDIT_CARD, "4111222233334444", "Aarav Sharma", "12/28", "123", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maskedAccount").value("XXXX-XXXX-XXXX-4444"))
                .andReturn();
        UUID secondPaymentId = UUID.fromString(objectMapper.readTree(cardPayRes.getResponse().getContentAsString()).get("id").asText());

        MvcResult secondShipRes = mockMvc.perform(get("/api/v1/shipping/orders/" + secondOrderId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andReturn();
        UUID secondShipmentId = UUID.fromString(objectMapper.readTree(secondShipRes.getResponse().getContentAsString()).get("id").asText());

        // Non-admin denied on admin endpoint
        mockMvc.perform(patch("/api/v1/shipping/" + secondShipmentId + "/status")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateShipmentStatusRequest(ShipmentStatus.DELIVERED, "Bengaluru", "Delivered"))))
                .andExpect(status().isForbidden());

        // 8. Admin login & admin operations
        MvcResult adminLoginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin@bookworm.com", "Password@123", null))))
                .andExpect(status().isOk())
                .andReturn();
        String adminToken = objectMapper.readValue(adminLoginRes.getResponse().getContentAsString(), AuthResponse.class).accessToken();

        mockMvc.perform(patch("/api/v1/shipping/" + secondShipmentId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateShipmentStatusRequest(ShipmentStatus.DELIVERED, "Bengaluru", "Delivered to door"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));

        mockMvc.perform(post("/api/v1/orders/" + secondOrderId + "/return")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CancelOrderRequest("Damaged spine"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURN_REQUESTED"));

        mockMvc.perform(post("/api/v1/payments/" + secondPaymentId + "/refund")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefundRequest(BigDecimal.valueOf(100), "Partial refund"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROCESSED"));

        // Admin catalog + coupon CRUD
        mockMvc.perform(post("/api/v1/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryRequest("Essays", null, "Curated essays", 25))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/authors")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthorRequest("Maya Lin", "Essayist", null, "India"))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/publishers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PublisherRequest("Lotus Books", "https://lotus.example.com", "India"))))
                .andExpect(status().isCreated());

        BookCreateRequest newBookReq = new BookCreateRequest(
                "9789999000111", "Quiet Mornings", "Mindful daily reflections", "Full text",
                BigDecimal.valueOf(299), BookFormat.HARDCOVER, "English", 180, 40, 3,
                false, true, true, null, "#1e293b",
                PUBLISHER_ABC_ID, List.of(AUTHOR_DANIEL_ID), List.of(CATEGORY_SELF_HELP_ID));
        MvcResult createdBookRes = mockMvc.perform(post("/api/v1/books")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newBookReq)))
                .andExpect(status().isCreated())
                .andReturn();
        UUID createdBookId = UUID.fromString(objectMapper.readTree(createdBookRes.getResponse().getContentAsString()).get("id").asText());

        BookCreateRequest updateBookReq = new BookCreateRequest(
                "9789999000111", "Quiet Mornings Revised", "Updated reflections", "Full text",
                BigDecimal.valueOf(319), BookFormat.HARDCOVER, "English", 190, 50, 3,
                true, true, true, null, "#1e293b",
                PUBLISHER_ABC_ID, List.of(AUTHOR_DANIEL_ID), List.of(CATEGORY_SELF_HELP_ID));
        mockMvc.perform(put("/api/v1/books/" + createdBookId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateBookReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Quiet Mornings Revised"));

        mockMvc.perform(delete("/api/v1/books/" + createdBookId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/coupons")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateCouponRequest(
                                "SAVE20", "20% off", DiscountType.PERCENTAGE, BigDecimal.valueOf(20),
                                BigDecimal.valueOf(200), BigDecimal.valueOf(150),
                                OffsetDateTime.now().minusDays(1), OffsetDateTime.now().plusDays(30), 100))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("SAVE20"));

        // 9. Clean up address & verify 48h expired cancellation check
        mockMvc.perform(delete("/api/v1/users/me/addresses/" + savedAddressId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isNoContent());

        // Test 48-hour expiry directly on a fresh order
        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddToCartRequest(BOOK_JOY_ID, 1))))
                .andExpect(status().isOk());

        MvcResult thirdOrderRes = mockMvc.perform(post("/api/v1/orders/checkout")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CheckoutRequest(null, addrReq, null, 0))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode thirdNode = objectMapper.readTree(thirdOrderRes.getResponse().getContentAsString());
        UUID thirdOrderId = UUID.fromString(thirdNode.get("id").asText());

        Order oldOrder = orderRepository.findById(thirdOrderId).orElseThrow();
        oldOrder.setPlacedAt(OffsetDateTime.now().minusHours(49));
        orderRepository.saveAndFlush(oldOrder);

        mockMvc.perform(post("/api/v1/orders/" + thirdOrderId + "/cancel")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CancelOrderRequest("Too late"))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("CANCELLATION_WINDOW_EXPIRED"));

        // Remove unused shipmentId warning
        assert shipmentId != null;
        assert is(true).matches(true);
    }
}
