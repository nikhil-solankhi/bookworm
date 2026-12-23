# Prompt 1 — Requirements Analysis & Reverse-Engineered Backend Specification

**Project:** Book Worm — Online Bookstore E-Commerce Platform (IBM GenAI PoC)

---

## 1. Functional Requirements

| ID | Module | Requirement Description | Source Reference |
|---|---|---|---|
| FR-01 | Authentication & Identity | Support user registration with name, email, phone number (`+91` default / international), and password; email/phone + password login issuing JWT access & refresh tokens; password reset ("Forgot Password?"); and seamless **Guest** browsing session with guest-to-registered cart merge. | E-Store Home wireframe, Architecture diagram |
| FR-02 | Store & Policies | Support multi-store configuration, store catalogs, delivery SLAs (tentative delivery date calculation), tax rules, free delivery thresholds, and cancellation window policies (48-hour cancellation). | Architecture diagram, Use Case #12 |
| FR-03 | Catalog & Categories | Display 20+ book categories (`All`, `Romance`, `Mystery`, `Science Fiction`, `Fantasy`, `Historical`, `Biography`, `Self-help`, `Memoir`, `Travel`, `Cooking`, `Children's`, `Young Adult`, `Comics & Graphic Novels`, `Poetry`, `Drama`, `Science`, `Philosophy`, `Religion`, `Language Learning`). | Home / Catalogue wireframe |
| FR-04 | Book Browsing & Sections | Provide curated homepage sections: **Recommended for You**, **Bestsellers this Month**, and **New Launches**, each showing cover image, title, author, short blurb, format (`Paperback`, `Hard Cover`, `eBook`), category tags, price (`₹`), and tentative delivery date. | Home wireframe |
| FR-05 | Search, Filtering & Sorting | Support full-text search ("Search you want to read here") by title, author, ISBN, or description, plus filters for **Language**, **Format**, **Price Range**, **Category**, **Publisher/Brand**, and sorting by Relevance, Price (Low/High), Rating, Bestsellers, and New Launches. | Catalogue wireframe |
| FR-06 | Book Detail & Writers | Provide book detail view with breadcrumb (`Home / Category / Subcategory`), front/back cover preview, publisher link (`ABC Publishers`), language, average star rating, copies sold count, **About the Writer** biography, and **My Writers** directory. | Shopping Cart / Book Detail wireframe |
| FR-07 | Recommendations & Cross-Sell | Display **Related Reads** (cross-sell/upsell) on book detail pages and personalized **Recommended items based on Order History** on the home screen and cart. | Use Case #2, #7; Architecture diagram |
| FR-08 | Reviews & Ratings | Allow authenticated customers to submit a review (max 100–1000 chars, 1–5 star rating) and browse existing customer reviews per book; recalculate average rating and review count. | Book Detail wireframe |
| FR-09 | Wishlist | Allow authenticated users to add/remove books to **My Wishlist** and move wishlist items directly to the shopping cart. | Top Navbar & Book Detail wireframe |
| FR-10 | Shopping Cart | Allow guests and authenticated users to add books, adjust item quantities (`-` / `+`), remove items, and persist cart state across sessions. | Shopping Cart & Checkout wireframes |
| FR-11 | Checkout & Address Management | Support saved delivery addresses ("Use Saved Address") and new delivery address capture (`First Name`, `Last Name`, `Address`, `e-mail`, `City`, `Pin`, `Phone Number`, `State`, `Country`). | Payment & Purchase wireframe |
| FR-12 | Coupons & Gift Points | Support promo/coupon code validation & discount calculation ("Apply Coupon") and **Gift Points / Wallet** balance redemption at checkout. | Use Case #10, Architecture diagram |
| FR-13 | Payment Processing | Support multiple payment methods (**Credit Card**, **Debit Card**, **UPI**, **Wallet**), payment gateway simulation/integration, payment confirmation modal, and refund processing on cancellation/return. | Payment & Purchase wireframes |
| FR-14 | Order Management & Buy It Again | Provide **My Orders** order history, **Buy It Again** one-click reorder from past orders, order confirmation details, **Cancel Order within 48 hours** of placement, and **Return Order** workflow. | Use Case #2, #12; Architecture diagram |
| FR-15 | Shipment Tracking | Calculate shipping rates and approximate delivery date (`Delivery by Mon, 21 Jul`), create shipment records upon payment confirmation, track shipment status milestones, and support return shipments. | Architecture diagram |

---

## 2. Non-Functional Requirements

| Category | Requirement | Target / Specification |
|---|---|---|
| **Performance** | API response time (p95) for catalog search & read endpoints | `< 200 ms` |
| **Performance** | Checkout & payment transaction latency (p95) | `< 800 ms` |
| **Scalability** | Stateless REST services horizontally scalable on AWS App Runner | Auto-scale 1–10+ instances |
| **Availability** | Production uptime SLA | `99.9%` with Multi-AZ RDS PostgreSQL |
| **Security** | Authentication & Authorization | Stateless JWT (HS256/RS256) + Spring Security RBAC (`GUEST`, `CUSTOMER`, `ADMIN`) |
| **Security** | Data protection | BCrypt password hashing, TLS 1.2+, parameterized queries, no card CVV storage |
| **Data Integrity** | Concurrency & Auditability | Optimistic locking (`version`), UUID PKs, soft deletes (`is_deleted`), audit columns (`created_at`, `created_by`, `updated_at`, `updated_by`) |
| **Observability** | Logging, Metrics & Tracing | Structured JSON logs (CloudWatch), Actuator health checks, AWS X-Ray distributed tracing |
| **Maintainability** | Code quality & test coverage | Layered Spring Boot 3 / Java 21 architecture, OpenAPI 3.1 contract-first, `>= 80%` unit test coverage |
| **Portability** | Containerized deployment | Multi-stage Docker build + `docker-compose` + AWS CloudFormation |

---

## 3. User Roles

| Role | Description | Key Permissions |
|---|---|---|
| `GUEST` | Unauthenticated visitor browsing via "Continue as Guest" | Browse categories, books, writers, reviews; search/filter; manage guest cart (`X-Guest-Token`); view estimated delivery; prompted to authenticate or provide guest email at checkout. |
| `CUSTOMER` | Registered & authenticated shopper | All `GUEST` permissions plus manage profile & saved addresses, manage wishlist, submit reviews, apply coupons & redeem gift points, place orders, view order history ("Buy It Again"), track shipments, cancel orders within 48 hrs, request returns. |
| `ADMIN` | Store & catalog administrator | All `CUSTOMER` permissions plus CRUD on books, categories, authors, publishers, stores/policies, coupons; manage order/shipment statuses; process refunds; view store metrics. |

---

## 4. User Stories

1. **US-01 (Guest Access & Auth):** As a visitor, I want to sign in with email/phone and password, sign up for a new account, or continue as a guest so I can start browsing immediately without friction.
2. **US-02 (Browse & Filter Catalog):** As a shopper, I want to filter books by category, language, format, price range, and sort order, or search by keyword so I can quickly discover books I want to read.
3. **US-03 (View Book & Writer Details):** As a shopper, I want to view a book's full details, publisher, sales count, rating, tentative delivery date, author bio, reviews, and related reads so I can make an informed purchase decision.
4. **US-04 (Wishlist & Reviews):** As a customer, I want to save books to My Wishlist and leave star ratings with text reviews so I can track desired books and share feedback.
5. **US-05 (Cart & Checkout):** As a shopper, I want to add books to my shopping cart, adjust quantities, select or enter a delivery address, apply a coupon, and redeem gift points so I see the exact grand total before paying.
6. **US-06 (Payment & Confirmation):** As a shopper, I want to pay via Credit Card, Debit Card, UPI, or Wallet and see an immediate purchase confirmation with my ordered books and delivery estimate.
7. **US-07 (Order History, Buy Again & 48h Cancel):** As a customer, I want to view My Orders, track shipments, reorder past purchases with "Buy It Again", or cancel an order within 48 hours of purchase with automatic refund initiation.
8. **US-08 (Recommendations):** As a customer, I want personalized book recommendations based on my order history and related reads on book pages.
9. **US-09 (Catalog Admin):** As an admin, I want to manage books, authors, publishers, categories, coupons, and shipment statuses so the store inventory and promotions remain up to date.

---

## 5. Business Capabilities

- **Identity & Access Management:** Registration, authentication, JWT lifecycle, guest sessions, role & entitlement enforcement.
- **Storefront & Merchandising:** Store policies, curated collections (Recommended, Bestsellers, New Launches), cross-sell/upsell ("Related Reads").
- **Catalog Management:** Books, categories, authors ("My Writers"), publishers/brands, inventory & pricing.
- **Customer Engagement:** Wishlist management, ratings & reviews, personalized recommendations.
- **Cart & Promotions:** Persistent cart, coupon validation, gift points / loyalty wallet accrual and redemption.
- **Order Orchestration:** Checkout, order creation, 48-hour cancellation policy enforcement, return authorization, Buy It Again.
- **Payment & Settlement:** Multi-method payment processing, payment confirmation, refund execution.
- **Fulfillment & Shipping:** Shipping rate & ETA calculation, shipment tracking, return logistics.

---

## 6. Domain Boundaries

| Domain | Core Responsibilities | Collaborators |
|---|---|---|
| **Identity & User** | Users, roles, credentials, saved addresses, gift points wallet | Orders, Reviews, Wishlist, Cart |
| **Catalog** | Store, Categories, Authors, Publishers, Books, Inventory, Search | Cart, Orders, Recommendations, Reviews |
| **Engagement** | Wishlist, Reviews & Ratings, Order-history Recommendations | Catalog, User, Orders |
| **Cart & Promotions** | Shopping cart, cart items, coupons & discount rules | Catalog, Orders, User |
| **Order Management** | Orders, order items, status lifecycle, 48-hr cancel rule, Buy It Again | Cart, Payment, Shipping, Catalog, User |
| **Payment** | Payment transactions, method details (tokenized), refunds, gift-point debits | Order, User |
| **Shipping** | Shipments, carrier tracking, delivery ETA, shipping rate, return shipments | Order, Store |

---

## 7. Backend Modules

1. `auth` / `security` — JWT provider, filter, Spring Security config, registration/login/refresh/forgot-password.
2. `user` — User profile, saved addresses, gift points balance.
3. `catalog` — Stores, categories, authors, publishers, books, specifications search/filtering.
4. `engagement` — Wishlist, reviews/ratings, recommendations engine.
5. `cart` — Cart lifecycle, guest-to-user cart merge, item quantity updates.
6. `coupon` — Coupon management, eligibility validation, discount calculation.
7. `order` — Checkout orchestration, order history, Buy It Again, 48-hour cancel, returns.
8. `payment` — Payment gateway facade (Card/UPI/Wallet), payment confirmation, refunds.
9. `shipping` — Rate calculation, ETA estimation, shipment tracking, return shipments.
10. `common` — Base auditing entity, `ProblemDetail` global exception handler, pagination/DTO utilities.

---

## 8. API Domains

1. **Authentication** (`/api/v1/auth/**`)
2. **Users** (`/api/v1/users/**`)
3. **Authors** (`/api/v1/authors/**`)
4. **Publishers** (`/api/v1/publishers/**`)
5. **Categories** (`/api/v1/categories/**`)
6. **Books** (`/api/v1/books/**`)
7. **Search** (`/api/v1/search/**`)
8. **Wishlist** (`/api/v1/wishlist/**`)
9. **Cart** (`/api/v1/cart/**`)
10. **Orders** (`/api/v1/orders/**`)
11. **Payments** (`/api/v1/payments/**`)
12. **Shipping** (`/api/v1/shipping/**`)
13. **Reviews** (`/api/v1/books/{bookId}/reviews/**`, `/api/v1/reviews/**`)
14. **Coupons** (`/api/v1/coupons/**`)
15. **Recommendations** (`/api/v1/recommendations/**`)

---

## 9. Data Ownership Matrix

| Data Entity / Aggregate | Owning Module | Read Consumers | Write Owner |
|---|---|---|---|
| `users`, `user_addresses`, `wallet_transactions` | `user` / `auth` | `order`, `payment`, `review`, `wishlist` | `user` / `auth` |
| `stores`, `categories`, `authors`, `publishers`, `books` | `catalog` | `cart`, `order`, `wishlist`, `review`, `recommendations` | `catalog` |
| `wishlists`, `wishlist_items` | `engagement` | `catalog` (UI flags) | `engagement` |
| `reviews` | `engagement` | `catalog` (aggregated rating) | `engagement` |
| `carts`, `cart_items` | `cart` | `order` (checkout snapshot) | `cart` |
| `coupons`, `coupon_usages` | `coupon` | `cart`, `order` | `coupon` |
| `orders`, `order_items` | `order` | `payment`, `shipping`, `recommendations`, `engagement` | `order` |
| `payments`, `refunds` | `payment` | `order` | `payment` |
| `shipments`, `shipment_events` | `shipping` | `order` | `shipping` |

---

## 10. Assumptions

- Currency is Indian Rupee (`INR` / `₹`) as depicted in all UI wireframes, with extensible `currency` field (`INR` default).
- Phone numbers default to `+91` country code per the Checkout wireframe, while supporting international formats.
- Payment gateway (`Credit Card`, `Debit Card`, `UPI`, `Wallet`) is implemented via an extensible gateway abstraction with a deterministic sandbox/simulated processor so end-to-end checkout and refunds run locally and in tests without external PCI credentials.
- Tentative delivery dates are calculated dynamically using store SLA rules (`processingDays + transitDays`, e.g., +5 business days) and formatted cleanly.
- "Cancel Order Within 48 hrs" compares `now() - order.placed_at <= 48 hours` and forbids cancellation of already-delivered orders unless returned.
- Recommendations combine order history category/author affinity with fallback to top-rated/bestselling books for new or guest users.

---

## 11. Out Of Scope Items

- Live third-party payment gateway PCI-DSS production merchant onboarding (Stripe/Razorpay production keys).
- Real-time external logistics carrier webhooks (FedEx/BlueDart/Delhivery live polling).
- Physical warehouse barcode scanning / multi-warehouse ERP inventory sync.
- Digital DRM eBook reader / file streaming infrastructure (eBook is modeled as a catalog format).
- Multi-currency FX conversion and international customs tax engines.
- Native iOS / Android mobile apps (responsive web frontend covers mobile/desktop viewports).
