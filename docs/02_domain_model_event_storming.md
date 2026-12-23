# Prompt 2 — Event Storming & Domain-Driven Design (DDD) Model

**Project:** Book Worm Online Bookstore

---

## 1. Bounded Contexts

| Bounded Context | Core Responsibility | Upstream / Downstream Relationships |
|---|---|---|
| **Identity & Access Context** | User registration, login, guest tokens, JWT security, roles, saved addresses, gift point wallet | Upstream to Cart, Order, Payment, Engagement |
| **Catalog & Merchandising Context** | Books, Categories, Authors, Publishers, Stores/Policies, Search, Related Reads | Upstream to Cart, Order, Engagement, Recommendations |
| **Customer Engagement Context** | Wishlist, Book Reviews & Ratings, Order-History Recommendations | Downstream of Catalog & Order |
| **Shopping Cart & Promotions Context** | Active Cart, Cart Items, Coupon validation & discount calculation | Downstream of Catalog & Identity; Upstream to Order |
| **Order Management Context** | Order lifecycle, Checkout orchestration, 48-hr Cancellation, Returns, Buy It Again | Orchestrates Cart, Coupon, Payment, Shipping |
| **Payment & Settlement Context** | Payment authorization/capture (Card/UPI/Wallet), Gift Point debit, Refunds | Downstream of Order & Identity |
| **Fulfillment & Shipping Context** | Shipping rate/ETA calculation, Shipment creation, Tracking timeline, Return shipments | Downstream of Order & Catalog |

### Context Map (Mermaid)

```mermaid
flowchart LR
    Identity["Identity & Access Context"] -->|Customer / Guest / Wallet| Cart["Cart & Promotions Context"]
    Identity -->|Customer & Addresses| Order["Order Management Context"]
    Catalog["Catalog & Merchandising Context"] -->|Book / Price / Stock| Cart
    Catalog -->|Book Metadata| Engagement["Engagement Context"]
    Cart -->|Cart Snapshot & Coupon| Order
    Order -->|Payment Request / Refund| Payment["Payment & Settlement Context"]
    Order -->|Shipment Request / Return| Shipping["Fulfillment & Shipping Context"]
    Order -->|Purchase History| Engagement
```

---

## 2. Aggregates

| Aggregate Root | Bounded Context | Child Entities / Value Objects | Invariants Enforced |
|---|---|---|---|
| `User` | Identity & Access | `UserAddress`, `GiftPointBalance`, `Role` | Unique email; non-negative gift points; max 1 default shipping address |
| `Book` | Catalog | `BookFormat`, `Money`, `InventoryCount`, `Category`, `Author`, `Publisher` | Unique ISBN-13; `price >= 0`; `stockQuantity >= 0`; rating in `[0.0, 5.0]` |
| `Wishlist` | Engagement | `WishlistItem` | One wishlist per user; no duplicate books in a user's wishlist |
| `Review` | Engagement | `Rating`, `ReviewComment` | Rating 1..5; comment length `<= 1000` (UI quick review `<= 100` / extensible); 1 review per user per book |
| `Cart` | Cart & Promotions | `CartItem`, `CouponCode` | One active cart per user or guest token; `quantity >= 1`; subtotal reflects current book prices |
| `Coupon` | Cart & Promotions | `DiscountType`, `ValidityWindow` | Code uppercase unique; `usageCount <= maxUsage`; valid within `[validFrom, validUntil]` |
| `Order` | Order Management | `OrderItem`, `ShippingAddressSnapshot`, `OrderStatus` | Total `>= 0`; cancellation only allowed within 48 hours of `placedAt` and before `DELIVERED` |
| `Payment` | Payment & Settlement | `PaymentMethod`, `PaymentStatus`, `Refund` | Refund amount `<= capturedAmount`; idempotent transaction reference |
| `Shipment` | Fulfillment & Shipping | `ShipmentEvent`, `TrackingNumber`, `DeliveryEstimate` | Valid status progression; return shipment only for `DELIVERED` orders |

---

## 3. Entities

| Entity | Aggregate | Key Attributes |
|---|---|---|
| `User` | `User` | `id`, `firstName`, `lastName`, `email`, `phone`, `passwordHash`, `role`, `giftPoints`, `isActive` |
| `UserAddress` | `User` | `id`, `userId`, `firstName`, `lastName`, `addressLine1`, `addressLine2`, `city`, `state`, `pinCode`, `country`, `phone`, `email`, `isDefault` |
| `Store` | `Store` | `id`, `code`, `name`, `taxRate`, `freeDeliveryThreshold`, `defaultShippingFee`, `cancellationWindowHours` |
| `Category` | `Category` | `id`, `name`, `slug`, `description`, `displayOrder` |
| `Author` | `Author` | `id`, `name`, `bio`, `avatarUrl`, `nationality` |
| `Publisher` | `Publisher` | `id`, `name`, `website`, `country` |
| `Book` | `Book` | `id`, `isbn`, `title`, `description`, `price`, `format`, `language`, `pageCount`, `stockQuantity`, `soldCount`, `averageRating`, `reviewCount`, `isBestseller`, `isNewLaunch`, `isRecommended`, `deliveryDays`, `coverImageUrl`, `backCoverImageUrl`, `publisherId` |
| `WishlistItem` | `Wishlist` | `id`, `wishlistId`, `bookId`, `addedAt` |
| `Review` | `Review` | `id`, `bookId`, `userId`, `reviewerName`, `rating`, `comment` |
| `Cart` | `Cart` | `id`, `userId`, `guestToken`, `appliedCouponCode` |
| `CartItem` | `Cart` | `id`, `cartId`, `bookId`, `quantity`, `unitPrice` |
| `Coupon` | `Coupon` | `id`, `code`, `description`, `discountType`, `discountValue`, `minOrderAmount`, `maxDiscountAmount`, `validFrom`, `validUntil`, `maxUsage`, `usageCount` |
| `Order` | `Order` | `id`, `orderNumber`, `userId`, `status`, `subtotalAmount`, `taxAmount`, `shippingAmount`, `discountAmount`, `giftPointsRedeemed`, `giftPointsDiscount`, `totalAmount`, `couponCode`, `placedAt`, `cancelledAt`, `cancellationReason` |
| `OrderItem` | `Order` | `id`, `orderId`, `bookId`, `bookTitle`, `authorName`, `coverImageUrl`, `quantity`, `unitPrice`, `lineTotal` |
| `Payment` | `Payment` | `id`, `orderId`, `transactionReference`, `paymentMethod`, `amount`, `currency`, `status`, `paidAt`, `failureReason` |
| `Refund` | `Payment` | `id`, `paymentId`, `orderId`, `amount`, `status`, `reason`, `processedAt` |
| `Shipment` | `Shipment` | `id`, `orderId`, `trackingNumber`, `carrier`, `status`, `shippingFee`, `estimatedDeliveryDate`, `shippedAt`, `deliveredAt` |
| `ShipmentEvent` | `Shipment` | `id`, `shipmentId`, `status`, `location`, `description`, `occurredAt` |

---

## 4. Value Objects

| Value Object | Attributes | Validation / Behavior |
|---|---|---|
| `Money` | `amount: BigDecimal`, `currency: String` | Non-negative scale 2; `INR` default |
| `AddressSnapshot` | `firstName`, `lastName`, `email`, `phone`, `addressLine`, `city`, `state`, `pinCode`, `country` | Immutable copy stored on `Order` at checkout |
| `BookFormat` | Enum: `PAPERBACK`, `HARDCOVER`, `EBOOK`, `AUDIOBOOK` | Determines shipping applicability |
| `UserRole` | Enum: `GUEST`, `CUSTOMER`, `ADMIN` | RBAC authority mapping |
| `PaymentMethod` | Enum: `CREDIT_CARD`, `DEBIT_CARD`, `UPI`, `WALLET` | Gateway routing |
| `Rating` | `value: int` | Must be between `1` and `5` |
| `DeliveryEstimate` | `minDays: int`, `estimatedDate: LocalDate`, `formattedLabel: String` | e.g., `"Delivery by Mon, 21 Jul"` |

---

## 5. Domain Events

| Event Name | Producer Aggregate | Trigger | Downstream Consumers |
|---|---|---|---|
| `UserRegisteredEvent` | `User` | Customer completes registration | Welcome bonus gift points grant |
| `GuestCartMergedEvent` | `Cart` | Guest logs in with existing guest token | `Cart` service |
| `BookStockReservedEvent` | `Book` | Order placed | `Catalog` inventory |
| `OrderPlacedEvent` | `Order` | Checkout completed | `Payment`, `Notification` |
| `PaymentSucceededEvent` | `Payment` | Gateway authorizes & captures payment | `Order` (`CONFIRMED`), `Shipment` (create shipment), `User` (credit earned gift points), `Book` (increment `soldCount`) |
| `PaymentFailedEvent` | `Payment` | Gateway declines payment | `Order` (`PAYMENT_FAILED`), `Book` (release stock) |
| `OrderCancelledEvent` | `Order` | Customer cancels within 48 hrs | `Payment` (`Refund` initiated), `Book` (restore stock), `Shipment` (`CANCELLED`) |
| `ReturnRequestedEvent` | `Order` | Customer requests return after delivery | `Shipment` (create return pickup), `Payment` (pending refund) |
| `ShipmentDispatchedEvent` | `Shipment` | Carrier picks up package | `Order` (`SHIPPED`) |
| `ShipmentDeliveredEvent` | `Shipment` | Package delivered | `Order` (`DELIVERED`) |
| `ReviewSubmittedEvent` | `Review` | Customer submits review | `Book` (recompute `averageRating` & `reviewCount`) |

---

## 6. Commands

| Command | Actor | Target Aggregate | Outcome |
|---|---|---|---|
| `RegisterUserCommand` | Guest | `User` | Creates `CUSTOMER` user + JWT |
| `AuthenticateUserCommand` | Guest / Customer | `User` | Issues JWT access/refresh tokens |
| `AddItemToCartCommand` | Guest / Customer | `Cart` | Adds or increments book in cart |
| `ApplyCouponCommand` | Guest / Customer | `Cart` / `Coupon` | Validates coupon & recalculates totals |
| `AddToWishlistCommand` | Customer | `Wishlist` | Saves book to wishlist |
| `SubmitReviewCommand` | Customer | `Review` | Creates review & updates book rating |
| `CheckoutOrderCommand` | Customer | `Order` | Validates address/stock/coupon/gift points, creates `Order` |
| `ProcessPaymentCommand` | Customer | `Payment` | Charges Card/UPI/Wallet, confirms order, creates shipment |
| `CancelOrderCommand` | Customer / Admin | `Order` | Enforces 48-hour rule, cancels order, initiates refund |
| `BuyAgainCommand` | Customer | `Cart` | Copies past order items into active cart |
| `UpdateShipmentStatusCommand` | Admin | `Shipment` | Appends `ShipmentEvent` and updates `Order` status |

---

## 7. Read Models

| Read Model | Purpose | Backing Sources |
|---|---|---|
| `HomeStorefrontView` | Sections: `Recommended for You`, `Bestsellers this Month`, `New Launches` + Categories | `books`, `categories`, `authors`, `orders` |
| `BookDetailView` | Full book info, publisher, rating, sold count, author bio, reviews, `Related Reads` | `books`, `authors`, `publishers`, `reviews` |
| `CartSummaryView` | Items, subtotal, tax, shipping fee, coupon discount, gift points discount, grand total | `carts`, `cart_items`, `coupons`, `stores` |
| `OrderHistorySummaryView` | Past orders with status, cancellation eligibility (`canCancelWithin48Hours`), shipment ETA, `Buy Again` items | `orders`, `order_items`, `payments`, `shipments` |
| `WriterDirectoryView` | Authors list (`My Writers`) with book counts and top titles | `authors`, `books` |

---

## 8. Relationships

```mermaid
erDiagram
    USER ||--o{ USER_ADDRESS : has
    USER ||--o| WISHLIST : owns
    USER ||--o| CART : owns
    USER ||--o{ ORDER : places
    USER ||--o{ REVIEW : writes
    PUBLISHER ||--o{ BOOK : publishes
    CATEGORY }o--o{ BOOK : classifies
    AUTHOR }o--o{ BOOK : writes
    BOOK ||--o{ REVIEW : receives
    WISHLIST ||--o{ WISHLIST_ITEM : contains
    BOOK ||--o{ WISHLIST_ITEM : referenced_by
    CART ||--o{ CART_ITEM : contains
    BOOK ||--o{ CART_ITEM : referenced_by
    ORDER ||--o{ ORDER_ITEM : contains
    BOOK ||--o{ ORDER_ITEM : snapshot_of
    ORDER ||--o{ PAYMENT : paid_by
    PAYMENT ||--o{ REFUND : refunded_by
    ORDER ||--o| SHIPMENT : fulfilled_by
    SHIPMENT ||--o{ SHIPMENT_EVENT : tracks
    COUPON ||--o{ ORDER : applied_to
```

---

## 9. State Transitions

### Order Lifecycle State Machine

```mermaid
stateDiagram-v2
    [*] --> PENDING_PAYMENT: CheckoutOrderCommand
    PENDING_PAYMENT --> CONFIRMED: PaymentSucceededEvent
    PENDING_PAYMENT --> PAYMENT_FAILED: PaymentFailedEvent
    PAYMENT_FAILED --> CONFIRMED: Retry PaymentSucceededEvent
    PENDING_PAYMENT --> CANCELLED: CancelOrderCommand (within 48h)
    CONFIRMED --> PROCESSING: Fulfillment Started
    CONFIRMED --> CANCELLED: CancelOrderCommand (within 48h)
    PROCESSING --> CANCELLED: CancelOrderCommand (within 48h)
    PROCESSING --> SHIPPED: ShipmentDispatchedEvent
    SHIPPED --> DELIVERED: ShipmentDeliveredEvent
    DELIVERED --> RETURN_REQUESTED: ReturnRequestedEvent
    RETURN_REQUESTED --> RETURNED: ReturnPickupCompleted
    CANCELLED --> REFUNDED: RefundProcessedEvent
    RETURNED --> REFUNDED: RefundProcessedEvent
```

### Payment Lifecycle State Machine

```mermaid
stateDiagram-v2
    [*] --> INITIATED: ProcessPaymentCommand
    INITIATED --> SUCCEEDED: Gateway Approved
    INITIATED --> FAILED: Gateway Declined
    SUCCEEDED --> REFUND_PENDING: Order Cancelled / Returned
    REFUND_PENDING --> REFUNDED: Refund Settled
```

### Shipment Lifecycle State Machine

```mermaid
stateDiagram-v2
    [*] --> LABEL_CREATED: PaymentSucceededEvent
    LABEL_CREATED --> PACKED: Warehouse Packed
    PACKED --> IN_TRANSIT: Handed to Carrier
    IN_TRANSIT --> OUT_FOR_DELIVERY: Local Hub Reached
    OUT_FOR_DELIVERY --> DELIVERED: Delivered to Customer
    LABEL_CREATED --> CANCELLED: OrderCancelledEvent
    PACKED --> CANCELLED: OrderCancelledEvent
    DELIVERED --> RETURN_REQUESTED: ReturnRequestedEvent
    RETURN_REQUESTED --> RETURNED: Return Received
```
