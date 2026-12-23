# Prompt 5 — API Resource Model

**Base URL:** `/api/v1`  
**Content Type:** `application/json`  
**Error Format:** RFC 7807 `application/problem+json` (`ProblemDetail`)

---

## Domain Endpoints Matrix

### 1. Authentication (`/api/v1/auth`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| Register Customer | `POST` | `/api/v1/auth/register` | `RegisterRequest` (`firstName`, `lastName`, `email`, `phone`, `password`) | `AuthResponse` (`accessToken`, `refreshToken`, `user`) | Valid email, password >= 8 chars, valid phone | `400`, `409` (`EMAIL_ALREADY_EXISTS`) |
| Login | `POST` | `/api/v1/auth/login` | `LoginRequest` (`identifier` email/phone, `password`, optional `guestToken`) | `AuthResponse` | Non-blank identifier & password | `400`, `401` (`INVALID_CREDENTIALS`) |
| Guest Session | `POST` | `/api/v1/auth/guest` | None | `GuestSessionResponse` (`guestToken`, `role=GUEST`, `expiresAt`) | None | `500` |
| Forgot Password | `POST` | `/api/v1/auth/forgot-password` | `ForgotPasswordRequest` (`email`) | `MessageResponse` | Valid email | `400`, `404` (`USER_NOT_FOUND`) |
| Refresh Token | `POST` | `/api/v1/auth/refresh` | `RefreshTokenRequest` (`refreshToken`) | `AuthResponse` | Non-blank refreshToken | `401` (`INVALID_TOKEN`) |

### 2. Users (`/api/v1/users`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| Get Current Profile | `GET` | `/api/v1/users/me` | — | `UserProfileResponse` (`id`, `firstName`, `lastName`, `email`, `phone`, `role`, `giftPoints`) | Authenticated JWT | `401` |
| Update Profile | `PUT` | `/api/v1/users/me` | `UpdateProfileRequest` | `UserProfileResponse` | Non-blank names, phone format | `400`, `401` |
| List Saved Addresses | `GET` | `/api/v1/users/me/addresses` | — | `List<AddressResponse>` | Authenticated JWT | `401` |
| Add Saved Address | `POST` | `/api/v1/users/me/addresses` | `AddressRequest` | `AddressResponse` | Required fields, 6-digit PIN | `400`, `401` |
| Delete Saved Address | `DELETE` | `/api/v1/users/me/addresses/{addressId}` | — | `204 No Content` | Valid UUID, ownership check | `401`, `403`, `404` |
| Gift Points Wallet | `GET` | `/api/v1/users/me/wallet` | — | `WalletResponse` (`giftPoints`, `pointsValueInr`, `transactions`) | Authenticated JWT | `401` |

### 3. Authors (`/api/v1/authors`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| List Writers | `GET` | `/api/v1/authors` | Query: `q`, `page`, `size` | `PagedResponse<AuthorResponse>` | `page >= 0`, `size <= 50` | `400` |
| Get Writer Detail | `GET` | `/api/v1/authors/{authorId}` | — | `AuthorDetailResponse` (bio + published books) | Valid UUID | `404` |
| Create Author (Admin) | `POST` | `/api/v1/authors` | `AuthorRequest` | `AuthorResponse` | `ADMIN` role, non-blank name | `400`, `401`, `403` |

### 4. Publishers (`/api/v1/publishers`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| List Publishers | `GET` | `/api/v1/publishers` | Query: `page`, `size` | `PagedResponse<PublisherResponse>` | `page >= 0`, `size <= 50` | `400` |
| Get Publisher | `GET` | `/api/v1/publishers/{publisherId}` | — | `PublisherResponse` | Valid UUID | `404` |
| Create Publisher (Admin) | `POST` | `/api/v1/publishers` | `PublisherRequest` | `PublisherResponse` | `ADMIN` role | `400`, `401`, `403` |

### 5. Categories (`/api/v1/categories`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| List Categories | `GET` | `/api/v1/categories` | — | `List<CategoryResponse>` | None | `500` |
| Create Category (Admin) | `POST` | `/api/v1/categories` | `CategoryRequest` | `CategoryResponse` | `ADMIN` role, unique slug | `400`, `403`, `409` |

### 6. Books (`/api/v1/books`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| List / Filter Books | `GET` | `/api/v1/books` | Query: `category`, `language`, `format`, `minPrice`, `maxPrice`, `publisherId`, `authorId`, `section` (`RECOMMENDED`, `BESTSELLER`, `NEW_LAUNCH`), `sortBy`, `sortDir`, `page`, `size` | `PagedResponse<BookSummaryResponse>` | Valid numeric bounds & enums | `400` |
| Get Book Detail | `GET` | `/api/v1/books/{bookId}` | — | `BookDetailResponse` (book, publisher, authors, categories, tentativeDeliveryDate, relatedReads, reviews) | Valid UUID | `404` |
| Get Related Reads | `GET` | `/api/v1/books/{bookId}/related` | — | `List<BookSummaryResponse>` | Valid UUID | `404` |
| Create Book (Admin) | `POST` | `/api/v1/books` | `BookCreateRequest` | `BookDetailResponse` | `ADMIN` role, unique ISBN, `price >= 0` | `400`, `403`, `409` |
| Update Book (Admin) | `PUT` | `/api/v1/books/{bookId}` | `BookUpdateRequest` | `BookDetailResponse` | `ADMIN` role | `400`, `403`, `404` |
| Delete Book (Admin) | `DELETE` | `/api/v1/books/{bookId}` | — | `204 No Content` | `ADMIN` role (soft delete) | `403`, `404` |

### 7. Search (`/api/v1/search`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| Global Catalog Search | `GET` | `/api/v1/search` | Query: `q`, `category`, `language`, `format`, `minPrice`, `maxPrice`, `sortBy`, `page`, `size` | `PagedResponse<BookSummaryResponse>` | `page >= 0`, `size <= 50` | `400` |

### 8. Wishlist (`/api/v1/wishlist`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| Get Wishlist | `GET` | `/api/v1/wishlist` | — | `WishlistResponse` | Authenticated `CUSTOMER`/`ADMIN` | `401` |
| Add Book to Wishlist | `POST` | `/api/v1/wishlist/items` | `WishlistItemRequest` (`bookId`) | `WishlistResponse` | Valid `bookId` | `400`, `401`, `404` |
| Remove Wishlist Item | `DELETE` | `/api/v1/wishlist/items/{bookId}` | — | `WishlistResponse` | Valid UUID | `401`, `404` |
| Move Wishlist Item to Cart | `POST` | `/api/v1/wishlist/items/{bookId}/move-to-cart` | — | `CartResponse` | In stock check | `401`, `404`, `409` |

### 9. Cart (`/api/v1/cart`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| Get Active Cart | `GET` | `/api/v1/cart` | Header: `Authorization` or `X-Guest-Token` | `CartResponse` (items, subtotal, tax, deliveryCharges, discount, total) | Valid user or guest token | `400` |
| Add Item to Cart | `POST` | `/api/v1/cart/items` | `AddToCartRequest` (`bookId`, `quantity`) | `CartResponse` | `quantity >= 1`, stock available | `400`, `404`, `409` |
| Update Cart Item Qty | `PATCH` | `/api/v1/cart/items/{bookId}` | `UpdateCartItemRequest` (`quantity`) | `CartResponse` | `quantity >= 0` (0 removes) | `400`, `404`, `409` |
| Remove Cart Item | `DELETE` | `/api/v1/cart/items/{bookId}` | — | `CartResponse` | Valid UUID | `404` |
| Apply Coupon to Cart | `POST` | `/api/v1/cart/coupon` | `ApplyCouponRequest` (`couponCode`) | `CartResponse` | Active, non-expired coupon, min order met | `400`, `404`, `422` |
| Remove Coupon | `DELETE` | `/api/v1/cart/coupon` | — | `CartResponse` | — | `200` |

### 10. Orders (`/api/v1/orders`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| Checkout / Place Order | `POST` | `/api/v1/orders/checkout` | `CheckoutRequest` (`address`, `useSavedAddressId`, `couponCode`, `redeemGiftPoints`) | `OrderResponse` | Non-empty cart, valid address, sufficient stock & gift points | `400`, `401`, `409`, `422` |
| List My Orders | `GET` | `/api/v1/orders` | Query: `status`, `page`, `size` | `PagedResponse<OrderSummaryResponse>` | Authenticated user | `401` |
| Get Order Detail | `GET` | `/api/v1/orders/{orderId}` | — | `OrderResponse` (items, totals, payment, shipment, `cancellableUntil`) | Owner or `ADMIN` | `401`, `403`, `404` |
| Cancel Order (48h Rule) | `POST` | `/api/v1/orders/{orderId}/cancel` | `CancelOrderRequest` (`reason`) | `OrderResponse` | Within 48 hours of `placedAt`; not `DELIVERED` | `401`, `403`, `404`, `422` (`CANCELLATION_WINDOW_EXPIRED`) |
| Request Return | `POST` | `/api/v1/orders/{orderId}/return` | `ReturnOrderRequest` (`reason`) | `OrderResponse` | Order must be `DELIVERED` | `401`, `403`, `404`, `422` |
| Buy It Again | `POST` | `/api/v1/orders/{orderId}/buy-again` | — | `CartResponse` | Owner check; adds available items to cart | `401`, `403`, `404` |

### 11. Payments (`/api/v1/payments`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| Initiate / Complete Payment | `POST` | `/api/v1/payments` | `PaymentRequest` (`orderId`, `paymentMethod`, `cardNumber`, `cardHolderName`, `expiry`, `cvv`, `upiId`) | `PaymentResponse` | Method-specific fields validated; never persists CVV | `400`, `401`, `404`, `422` |
| Get Payment by Order | `GET` | `/api/v1/payments/order/{orderId}` | — | `PaymentResponse` | Owner or `ADMIN` | `401`, `403`, `404` |
| Process Refund (Admin) | `POST` | `/api/v1/payments/{paymentId}/refund` | `RefundRequest` (`amount`, `reason`) | `RefundResponse` | `ADMIN` role, `amount <= payment.amount` | `400`, `403`, `404`, `422` |

### 12. Shipping (`/api/v1/shipping`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| Calculate Shipping Quote | `POST` | `/api/v1/shipping/quote` | `ShippingQuoteRequest` (`pinCode`, `subtotal`) | `ShippingQuoteResponse` (`shippingFee`, `estimatedDeliveryDate`, `formattedDeliveryDate`) | Valid PIN | `400` |
| Track Shipment by Order | `GET` | `/api/v1/shipping/orders/{orderId}` | — | `ShipmentResponse` (carrier, trackingNumber, status, events) | Owner or `ADMIN` | `401`, `403`, `404` |
| Update Shipment Status (Admin) | `PATCH` | `/api/v1/shipping/{shipmentId}/status` | `UpdateShipmentStatusRequest` (`status`, `location`, `description`) | `ShipmentResponse` | `ADMIN` role, valid transition | `400`, `403`, `404` |

### 13. Reviews (`/api/v1/books/{bookId}/reviews`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| List Book Reviews | `GET` | `/api/v1/books/{bookId}/reviews` | Query: `page`, `size` | `PagedResponse<ReviewResponse>` | Valid book UUID | `404` |
| Submit Review | `POST` | `/api/v1/books/{bookId}/reviews` | `CreateReviewRequest` (`rating`, `comment`) | `ReviewResponse` | `rating` 1..5, `comment` 1..1000 chars | `400`, `401`, `404`, `409` |
| Delete Review | `DELETE` | `/api/v1/reviews/{reviewId}` | — | `204 No Content` | Author or `ADMIN` | `401`, `403`, `404` |

### 14. Coupons (`/api/v1/coupons`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| Validate Coupon | `POST` | `/api/v1/coupons/validate` | `CouponValidateRequest` (`code`, `orderSubtotal`) | `CouponValidationResponse` (`valid`, `discountAmount`, `message`) | Non-blank code | `400` |
| List Active Coupons | `GET` | `/api/v1/coupons` | — | `List<CouponResponse>` | Public active coupons or all for `ADMIN` | `200` |
| Create Coupon (Admin) | `POST` | `/api/v1/coupons` | `CreateCouponRequest` | `CouponResponse` | `ADMIN` role | `400`, `403`, `409` |

### 15. Recommendations (`/api/v1/recommendations`)
| Resource Name | Method | URI | Request DTO | Response DTO | Validation Rules | Error Codes |
|---|---|---|---|---|---|---|
| Personalized Recommendations | `GET` | `/api/v1/recommendations` | Query: `limit` (default 6) | `List<BookSummaryResponse>` | Uses order history for authenticated users; top rated fallback for guests | `200` |
