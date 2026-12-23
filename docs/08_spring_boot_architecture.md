# Prompt 8 — Spring Boot 3 Project Architecture

**Stack:** Java 21 · Spring Boot 3.3.x · Maven · PostgreSQL · Spring Security JWT · Spring Data JPA (Hibernate 6) · Flyway · Springdoc OpenAPI · MapStruct · Lombok · Testcontainers

---

## 1. Package Structure

```text
com.bookworm
├── BookwormApplication.java
├── common
│   ├── audit
│   │   ├── AuditableEntity.java          # Base UUID, created/updated audit, @Version, isDeleted
│   │   └── AuditorAwareImpl.java
│   ├── config
│   │   ├── OpenApiConfig.java
│   │   ├── WebCorsConfig.java
│   │   └── JacksonConfig.java
│   ├── dto
│   │   ├── PagedResponse.java
│   │   └── MessageResponse.java
│   └── exception
│       ├── BusinessException.java
│       ├── ResourceNotFoundException.java
│       ├── ConflictException.java
│       ├── UnauthorizedException.java
│       └── GlobalExceptionHandler.java   # RFC 7807 ProblemDetail handler
├── security
│   ├── JwtProvider.java
│   ├── JwtAuthenticationFilter.java
│   ├── SecurityConfig.java
│   ├── UserPrincipal.java
│   └── CustomUserDetailsService.java
├── auth
│   ├── controller/AuthController.java
│   ├── dto/...
│   └── service/AuthService.java
├── user
│   ├── entity/{User,UserAddress,WalletTransaction,UserRole}.java
│   ├── repository/...
│   ├── mapper/UserMapper.java
│   ├── dto/...
│   ├── service/UserService.java
│   └── controller/UserController.java
├── catalog
│   ├── entity/{Store,Category,Author,Publisher,Book,BookFormat}.java
│   ├── repository/{BookRepository,BookSpecification,CategoryRepository,AuthorRepository,PublisherRepository,StoreRepository}.java
│   ├── mapper/CatalogMapper.java
│   ├── dto/...
│   ├── service/CatalogService.java
│   └── controller/{BookController,CategoryController,AuthorController,PublisherController,SearchController}.java
├── engagement
│   ├── entity/{Wishlist,WishlistItem,Review}.java
│   ├── repository/...
│   ├── mapper/EngagementMapper.java
│   ├── dto/...
│   ├── service/{WishlistService,ReviewService,RecommendationService}.java
│   └── controller/{WishlistController,ReviewController,RecommendationController}.java
├── cart
│   ├── entity/{Cart,CartItem}.java
│   ├── repository/...
│   ├── dto/...
│   ├── service/CartService.java
│   └── controller/CartController.java
├── coupon
│   ├── entity/{Coupon,CouponUsage,DiscountType}.java
│   ├── repository/...
│   ├── dto/...
│   ├── service/CouponService.java
│   └── controller/CouponController.java
├── order
│   ├── entity/{Order,OrderItem,OrderStatus}.java
│   ├── repository/...
│   ├── dto/...
│   ├── service/OrderService.java
│   └── controller/OrderController.java
├── payment
│   ├── entity/{Payment,Refund,PaymentMethod,PaymentStatus,RefundStatus}.java
│   ├── repository/...
│   ├── dto/...
│   ├── service/PaymentService.java
│   └── controller/PaymentController.java
└── shipping
    ├── entity/{Shipment,ShipmentEvent,ShipmentStatus}.java
    ├── repository/...
    ├── dto/...
    ├── service/ShippingService.java
    └── controller/ShippingController.java
```

---

## 2. Layered Architecture

```mermaid
flowchart TB
    Controller["REST Controllers (@RestController, Bean Validation, Swagger)"]
    Security["Spring Security Filter Chain (JWT + RBAC)"]
    Service["Service Layer (@Service, @Transactional, Business Rules)"]
    Mapper["MapStruct Mappers (Entity <-> DTO)"]
    Repo["Spring Data JPA Repositories + JpaSpecificationExecutor"]
    DB["PostgreSQL 15+ (Flyway Managed Schema)"]

    Security --> Controller
    Controller --> Service
    Service --> Mapper
    Service --> Repo
    Repo --> DB
```

1. **Controller Layer:** Thin HTTP boundary, validates `@Valid` request payloads, delegates to services, maps cleanly to OpenAPI 3.1 contract.
2. **Security Layer:** Stateless `SecurityFilterChain`, `JwtAuthenticationFilter`, BCrypt password encoder, `@EnableMethodSecurity` for `GUEST`/`CUSTOMER`/`ADMIN`.
3. **Service Layer:** Enforces domain invariants (48-hour cancel window, stock checks, coupon eligibility, gift-point redemption, atomic checkout + payment + shipment creation), emits structured logs.
4. **Persistence Layer:** Hibernate 6 entities extending `AuditableEntity`, `@Version` optimistic locking, `@SQLRestriction("is_deleted = false")` soft delete filtering, `JpaSpecificationExecutor` dynamic catalog search.

---

## 3. Module Structure & Dependencies

- Single cohesive modular-monolith Maven project (`com.bookworm:bookworm-backend`) organized by vertical domain packages for clean separation and low operational overhead on AWS App Runner.
- **Core Maven Dependencies:**
  - `spring-boot-starter-web`, `spring-boot-starter-validation`, `spring-boot-starter-actuator`
  - `spring-boot-starter-data-jpa`, `spring-boot-starter-security`
  - `flyway-core`, `flyway-database-postgresql`, `postgresql`
  - `jjwt-api`, `jjwt-impl`, `jjwt-jackson` (JJWT 0.12.x)
  - `springdoc-openapi-starter-webmvc-ui` (OpenAPI 3.1 & Swagger UI)
  - `mapstruct` + `mapstruct-processor` + `lombok` + `lombok-mapstruct-binding`
  - `spring-boot-starter-test`, `spring-security-test`, `testcontainers` (`junit-jupiter`, `postgresql`), `h2` (fast local/unit fallback), `jacoco-maven-plugin` (`>= 80%` coverage gate).

---

## 4. Key Design Decisions

1. **Modular Monolith over Premature Microservices:** Keeps checkout, payment, inventory deduction, and gift-point debit in a single ACID `@Transactional` boundary while preserving clear module packages for future extraction.
2. **RFC 7807 `ProblemDetail`:** Native Spring Boot 3 `ProblemDetail` with custom `errorCode` and validation field maps gives consistent machine-readable errors.
3. **Dual Cart Identity:** Supports both `user_id` (authenticated) and `X-Guest-Token` (guest) with seamless cart merge upon login/registration.
4. **Soft Delete + Optimistic Locking:** All core entities use `@Version` to prevent lost updates on concurrent stock/order edits and `is_deleted` for audit trail retention.
