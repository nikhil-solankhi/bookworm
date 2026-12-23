# Prompt 3 — Physical Data Model (PostgreSQL, 3NF)

**Database Engine:** PostgreSQL 15+  
**Design Standards:**
- **Third Normal Form (3NF):** No transitive dependencies; many-to-many relationships (`book_categories`, `book_authors`) normalized into junction tables; address snapshots captured at order time for historical immutability.
- **UUID Primary Keys:** Every table uses `UUID` primary keys (`gen_random_uuid()`).
- **Audit Columns:** Every mutable table includes `created_at`, `created_by`, `updated_at`, `updated_by`.
- **Soft Delete Support:** Every domain table includes `is_deleted BOOLEAN NOT NULL DEFAULT FALSE`.
- **Optimistic Locking Support:** Every mutable table includes `version BIGINT NOT NULL DEFAULT 0`.

---

## 1. Entity Relationship Diagram

```mermaid
erDiagram
    users ||--o{ user_addresses : "has"
    users ||--o| wishlists : "owns"
    users ||--o| carts : "owns"
    users ||--o{ orders : "places"
    users ||--o{ reviews : "writes"
    users ||--o{ coupon_usages : "redeems"
    stores ||--o{ orders : "governs"
    publishers ||--o{ books : "publishes"
    books ||--o{ book_categories : "mapped"
    categories ||--o{ book_categories : "contains"
    books ||--o{ book_authors : "authored"
    authors ||--o{ book_authors : "writes"
    wishlists ||--o{ wishlist_items : "contains"
    books ||--o{ wishlist_items : "saved_in"
    carts ||--o{ cart_items : "contains"
    books ||--o{ cart_items : "added_to"
    orders ||--o{ order_items : "includes"
    books ||--o{ order_items : "ordered_as"
    orders ||--o{ payments : "settled_by"
    payments ||--o{ refunds : "has"
    orders ||--o| shipments : "shipped_via"
    shipments ||--o{ shipment_events : "logs"
    coupons ||--o{ coupon_usages : "tracks"
    coupons ||--o{ orders : "discounts"
```

---

## 2. Tables Overview (Grouped by Logical Domain)

| Group | Tables |
|---|---|
| `001_users.sql` | `users`, `user_addresses`, `wallet_transactions` |
| `002_catalog.sql` | `stores`, `categories`, `authors`, `publishers`, `books`, `book_categories`, `book_authors`, `wishlists`, `wishlist_items` |
| `003_orders.sql` | `carts`, `cart_items`, `orders`, `order_items` |
| `004_payments.sql` | `payments`, `refunds` |
| `005_shipping.sql` | `shipments`, `shipment_events` |
| `006_reviews.sql` | `reviews` |
| `007_coupons.sql` | `coupons`, `coupon_usages` |

---

## 3. Detailed Table, Column, Key, Constraint & Index Specifications

### Standard Audit & Concurrency Columns (Present on all domain tables)
- `id UUID PRIMARY KEY DEFAULT gen_random_uuid()`
- `created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()`
- `created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM'`
- `updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()`
- `updated_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM'`
- `version BIGINT NOT NULL DEFAULT 0`
- `is_deleted BOOLEAN NOT NULL DEFAULT FALSE`

### 3.1 `users`
- **Columns:** `id`, `first_name VARCHAR(100) NOT NULL`, `last_name VARCHAR(100) NOT NULL`, `email VARCHAR(255) NOT NULL`, `phone VARCHAR(20)`, `password_hash VARCHAR(255) NOT NULL`, `role VARCHAR(20) NOT NULL` (`GUEST`, `CUSTOMER`, `ADMIN`), `gift_points INTEGER NOT NULL DEFAULT 0`, `is_active BOOLEAN NOT NULL DEFAULT TRUE`, + audit/version/soft-delete columns.
- **PK:** `pk_users (id)`
- **Unique Constraints:** `uq_users_email (email)` (partial or active), `uq_users_phone (phone)` where not null.
- **Indexes:** `idx_users_email (email)`, `idx_users_role (role)`.

### 3.2 `user_addresses`
- **Columns:** `id`, `user_id UUID NOT NULL`, `first_name VARCHAR(100) NOT NULL`, `last_name VARCHAR(100) NOT NULL`, `email VARCHAR(255) NOT NULL`, `phone VARCHAR(20) NOT NULL`, `address_line VARCHAR(500) NOT NULL`, `city VARCHAR(100) NOT NULL`, `state VARCHAR(100) NOT NULL`, `pin_code VARCHAR(20) NOT NULL`, `country VARCHAR(100) NOT NULL DEFAULT 'India'`, `is_default BOOLEAN NOT NULL DEFAULT FALSE`, + audit columns.
- **PK:** `pk_user_addresses (id)`
- **FK:** `fk_user_addresses_user (user_id -> users.id)`
- **Indexes:** `idx_user_addresses_user_id (user_id)`.

### 3.3 `wallet_transactions`
- **Columns:** `id`, `user_id UUID NOT NULL`, `order_id UUID`, `transaction_type VARCHAR(20) NOT NULL` (`EARN`, `REDEEM`, `REFUND`), `points INTEGER NOT NULL`, `description VARCHAR(255)`, + audit columns.
- **PK:** `pk_wallet_transactions (id)`
- **FK:** `fk_wallet_tx_user (user_id -> users.id)`
- **Indexes:** `idx_wallet_tx_user_id (user_id)`.

### 3.4 `stores`
- **Columns:** `id`, `code VARCHAR(50) NOT NULL`, `name VARCHAR(150) NOT NULL`, `currency VARCHAR(10) NOT NULL DEFAULT 'INR'`, `tax_rate NUMERIC(5,4) NOT NULL DEFAULT 0.1200`, `default_shipping_fee NUMERIC(10,2) NOT NULL DEFAULT 0.00`, `free_delivery_threshold NUMERIC(10,2) NOT NULL DEFAULT 299.00`, `cancellation_window_hours INTEGER NOT NULL DEFAULT 48`, + audit columns.
- **PK:** `pk_stores (id)`
- **Unique:** `uq_stores_code (code)`

### 3.5 `categories`
- **Columns:** `id`, `name VARCHAR(100) NOT NULL`, `slug VARCHAR(120) NOT NULL`, `description VARCHAR(500)`, `display_order INTEGER NOT NULL DEFAULT 0`, + audit columns.
- **PK:** `pk_categories (id)`
- **Unique:** `uq_categories_slug (slug)`, `uq_categories_name (name)`
- **Indexes:** `idx_categories_display_order (display_order)`

### 3.6 `authors`
- **Columns:** `id`, `name VARCHAR(200) NOT NULL`, `slug VARCHAR(220) NOT NULL`, `bio TEXT`, `avatar_url VARCHAR(500)`, `nationality VARCHAR(100)`, + audit columns.
- **PK:** `pk_authors (id)`
- **Unique:** `uq_authors_slug (slug)`
- **Indexes:** `idx_authors_name (name)`

### 3.7 `publishers`
- **Columns:** `id`, `name VARCHAR(200) NOT NULL`, `slug VARCHAR(220) NOT NULL`, `website VARCHAR(255)`, `country VARCHAR(100)`, + audit columns.
- **PK:** `pk_publishers (id)`
- **Unique:** `uq_publishers_slug (slug)`, `uq_publishers_name (name)`

### 3.8 `books`
- **Columns:** `id`, `isbn VARCHAR(20) NOT NULL`, `title VARCHAR(255) NOT NULL`, `slug VARCHAR(280) NOT NULL`, `short_description VARCHAR(500) NOT NULL`, `full_description TEXT`, `price NUMERIC(10,2) NOT NULL`, `format VARCHAR(30) NOT NULL` (`PAPERBACK`, `HARDCOVER`, `EBOOK`, `AUDIOBOOK`), `language VARCHAR(50) NOT NULL DEFAULT 'English'`, `page_count INTEGER`, `stock_quantity INTEGER NOT NULL DEFAULT 100`, `sold_count INTEGER NOT NULL DEFAULT 0`, `average_rating NUMERIC(3,2) NOT NULL DEFAULT 0.00`, `review_count INTEGER NOT NULL DEFAULT 0`, `delivery_days INTEGER NOT NULL DEFAULT 4`, `is_bestseller BOOLEAN NOT NULL DEFAULT FALSE`, `is_new_launch BOOLEAN NOT NULL DEFAULT FALSE`, `is_recommended BOOLEAN NOT NULL DEFAULT FALSE`, `cover_image_url VARCHAR(500)`, `back_cover_image_url VARCHAR(500)`, `cover_theme_color VARCHAR(30)`, `publisher_id UUID`, + audit columns.
- **PK:** `pk_books (id)`
- **FK:** `fk_books_publisher (publisher_id -> publishers.id)`
- **Unique:** `uq_books_isbn (isbn)`, `uq_books_slug (slug)`
- **Indexes:** `idx_books_title (title)`, `idx_books_format (format)`, `idx_books_language (language)`, `idx_books_price (price)`, `idx_books_publisher (publisher_id)`, `idx_books_flags (is_bestseller, is_new_launch, is_recommended)`.

### 3.9 `book_categories` & `book_authors` (3NF Junction Tables)
- `book_categories`: `book_id UUID NOT NULL`, `category_id UUID NOT NULL`, PK `(book_id, category_id)`, FKs to `books.id` and `categories.id`.
- `book_authors`: `book_id UUID NOT NULL`, `author_id UUID NOT NULL`, `author_order INTEGER NOT NULL DEFAULT 1`, PK `(book_id, author_id)`, FKs to `books.id` and `authors.id`.

### 3.10 `wishlists` & `wishlist_items`
- `wishlists`: `id`, `user_id UUID NOT NULL`, + audit columns. Unique `uq_wishlists_user (user_id)`. FK `user_id -> users.id`.
- `wishlist_items`: `id`, `wishlist_id UUID NOT NULL`, `book_id UUID NOT NULL`, + audit columns. Unique `uq_wishlist_book (wishlist_id, book_id)`. FKs to `wishlists.id`, `books.id`.

### 3.11 `carts` & `cart_items`
- `carts`: `id`, `user_id UUID`, `guest_token VARCHAR(120)`, `applied_coupon_code VARCHAR(50)`, + audit columns. Unique `uq_carts_user (user_id)`, `uq_carts_guest (guest_token)`.
- `cart_items`: `id`, `cart_id UUID NOT NULL`, `book_id UUID NOT NULL`, `quantity INTEGER NOT NULL CHECK (quantity > 0)`, + audit columns. Unique `uq_cart_book (cart_id, book_id)`.

### 3.12 `orders` & `order_items`
- `orders`: `id`, `order_number VARCHAR(40) NOT NULL`, `user_id UUID NOT NULL`, `store_id UUID`, `coupon_id UUID`, `coupon_code VARCHAR(50)`, `status VARCHAR(30) NOT NULL`, `subtotal_amount NUMERIC(10,2) NOT NULL`, `tax_amount NUMERIC(10,2) NOT NULL`, `shipping_amount NUMERIC(10,2) NOT NULL`, `discount_amount NUMERIC(10,2) NOT NULL DEFAULT 0.00`, `gift_points_redeemed INTEGER NOT NULL DEFAULT 0`, `gift_points_discount NUMERIC(10,2) NOT NULL DEFAULT 0.00`, `total_amount NUMERIC(10,2) NOT NULL`, `shipping_first_name VARCHAR(100) NOT NULL`, `shipping_last_name VARCHAR(100) NOT NULL`, `shipping_email VARCHAR(255) NOT NULL`, `shipping_phone VARCHAR(20) NOT NULL`, `shipping_address_line VARCHAR(500) NOT NULL`, `shipping_city VARCHAR(100) NOT NULL`, `shipping_state VARCHAR(100) NOT NULL`, `shipping_pin_code VARCHAR(20) NOT NULL`, `shipping_country VARCHAR(100) NOT NULL`, `placed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()`, `cancelled_at TIMESTAMPTZ`, `cancellation_reason VARCHAR(500)`, + audit columns.
- **PK:** `pk_orders (id)`
- **Unique:** `uq_orders_number (order_number)`
- **FK:** `fk_orders_user (user_id -> users.id)`, `fk_orders_store (store_id -> stores.id)`
- **Indexes:** `idx_orders_user_placed (user_id, placed_at DESC)`, `idx_orders_status (status)`.
- `order_items`: `id`, `order_id UUID NOT NULL`, `book_id UUID NOT NULL`, `book_title VARCHAR(255) NOT NULL`, `author_name VARCHAR(200) NOT NULL`, `book_format VARCHAR(30) NOT NULL`, `cover_image_url VARCHAR(500)`, `quantity INTEGER NOT NULL`, `unit_price NUMERIC(10,2) NOT NULL`, `line_total NUMERIC(10,2) NOT NULL`, + audit columns.
- **FK:** `fk_order_items_order (order_id -> orders.id)`, `fk_order_items_book (book_id -> books.id)`.

### 3.13 `payments` & `refunds`
- `payments`: `id`, `order_id UUID NOT NULL`, `transaction_reference VARCHAR(100) NOT NULL`, `payment_method VARCHAR(30) NOT NULL`, `amount NUMERIC(10,2) NOT NULL`, `currency VARCHAR(10) NOT NULL DEFAULT 'INR'`, `status VARCHAR(30) NOT NULL`, `masked_account VARCHAR(50)`, `paid_at TIMESTAMPTZ`, `failure_reason VARCHAR(500)`, + audit columns.
- **Unique:** `uq_payments_tx_ref (transaction_reference)`
- **FK:** `fk_payments_order (order_id -> orders.id)`
- `refunds`: `id`, `payment_id UUID NOT NULL`, `order_id UUID NOT NULL`, `refund_reference VARCHAR(100) NOT NULL`, `amount NUMERIC(10,2) NOT NULL`, `status VARCHAR(30) NOT NULL`, `reason VARCHAR(500)`, `processed_at TIMESTAMPTZ`, + audit columns.
- **FK:** `fk_refunds_payment (payment_id -> payments.id)`, `fk_refunds_order (order_id -> orders.id)`.

### 3.14 `shipments` & `shipment_events`
- `shipments`: `id`, `order_id UUID NOT NULL`, `tracking_number VARCHAR(100) NOT NULL`, `carrier VARCHAR(100) NOT NULL DEFAULT 'BookWorm Express'`, `status VARCHAR(30) NOT NULL`, `shipping_fee NUMERIC(10,2) NOT NULL DEFAULT 0.00`, `estimated_delivery_date DATE NOT NULL`, `shipped_at TIMESTAMPTZ`, `delivered_at TIMESTAMPTZ`, + audit columns.
- **Unique:** `uq_shipments_order (order_id)`, `uq_shipments_tracking (tracking_number)`
- **FK:** `fk_shipments_order (order_id -> orders.id)`
- `shipment_events`: `id`, `shipment_id UUID NOT NULL`, `status VARCHAR(30) NOT NULL`, `location VARCHAR(150)`, `description VARCHAR(500) NOT NULL`, `occurred_at TIMESTAMPTZ NOT NULL DEFAULT NOW()`, + audit columns.

### 3.15 `reviews`
- **Columns:** `id`, `book_id UUID NOT NULL`, `user_id UUID NOT NULL`, `reviewer_name VARCHAR(150) NOT NULL`, `rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5)`, `comment VARCHAR(1000) NOT NULL`, + audit columns.
- **Unique:** `uq_reviews_book_user (book_id, user_id)`
- **FK:** `fk_reviews_book (book_id -> books.id)`, `fk_reviews_user (user_id -> users.id)`
- **Indexes:** `idx_reviews_book_created (book_id, created_at DESC)`

### 3.16 `coupons` & `coupon_usages`
- `coupons`: `id`, `code VARCHAR(50) NOT NULL`, `description VARCHAR(255)`, `discount_type VARCHAR(20) NOT NULL` (`FIXED`, `PERCENTAGE`), `discount_value NUMERIC(10,2) NOT NULL`, `min_order_amount NUMERIC(10,2) NOT NULL DEFAULT 0.00`, `max_discount_amount NUMERIC(10,2)`, `valid_from TIMESTAMPTZ NOT NULL`, `valid_until TIMESTAMPTZ NOT NULL`, `max_usage INTEGER`, `usage_count INTEGER NOT NULL DEFAULT 0`, `is_active BOOLEAN NOT NULL DEFAULT TRUE`, + audit columns.
- **Unique:** `uq_coupons_code (code)`
- `coupon_usages`: `id`, `coupon_id UUID NOT NULL`, `user_id UUID NOT NULL`, `order_id UUID NOT NULL`, `discount_applied NUMERIC(10,2) NOT NULL`, + audit columns.
- **FK:** `fk_coupon_usages_coupon (coupon_id -> coupons.id)`, `fk_coupon_usages_user (user_id -> users.id)`, `fk_coupon_usages_order (order_id -> orders.id)`.
