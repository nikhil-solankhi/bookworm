# Production Readiness & Architecture Scorecard

**System:** Book Worm Online Bookstore Platform (Spring Boot 3 + React 18 + PostgreSQL 16 + AWS App Runner)

---

## 1. Architecture Scorecard

| Dimension | Score (1–5) | Assessment Summary |
|---|---|---|
| **Performance** | **4.5 / 5** | Stateless Spring Boot 3 REST API with `spring.jpa.open-in-view=false`, indexed PostgreSQL lookups (`idx_books_title`, `idx_orders_user`, `idx_reviews_book`), HikariCP pooling, and lightweight Vite React production bundle (~64 KB gzipped JS). |
| **Cost** | **4.5 / 5** | AWS App Runner scales to low baseline CPU/memory during quiet hours without managing Kubernetes clusters; `db.t4g.medium` RDS Graviton offers strong price/performance with `gp3` storage autoscaling. |
| **Observability** | **4.5 / 5** | Spring Boot Actuator (`/actuator/health`, `info`, `metrics`), AWS CloudWatch structured logs (30-day retention), AWS X-Ray distributed tracing enabled on App Runner, and RFC 7807 `ProblemDetail` error correlation. |
| **Maintainability** | **5.0 / 5** | Clean vertical modular-monolith packages, Flyway versioned migrations, MapStruct compile-time mappers, OpenAPI 3.1 contract + Swagger UI, and automated JaCoCo >= 80% line coverage enforcement in CI. |

---

## 2. Key Architectural Risks & Mitigations

| Risk | Severity | Impact | Mitigation in Place / Recommended |
|---|---|---|---|
| **Concurrent inventory oversell on flash sales** | Medium | Two checkouts buying the last copy simultaneously | `@Version` optimistic locking on `Book` entity + `409 CONCURRENT_MODIFICATION` handler; add retry/backoff or pessimistic `SELECT FOR UPDATE` for high-concurrency SKUs. |
| **Simulated payment gateway in sandbox** | High (for live prod) | Demo payment processor auto-succeeds after validation | Isolated behind `PaymentService`; swap in Stripe/Razorpay SDK + webhook signature verification before accepting real money. |
| **H2 default profile vs PostgreSQL prod** | Low | Developers could accidentally run H2 in prod if profile unset | `application-prod.yml` enforces PostgreSQL driver/dialect; CloudFormation & `docker-compose.yml` explicitly inject `SPRING_PROFILES_ACTIVE=prod`. |
| **JWT secret rotation** | Medium | Static secret in local dev `application.yml` | Production uses AWS Secrets Manager (`JwtSecret`) injected at runtime; schedule secret rotation and asymmetric RS256 JWKS for multi-service expansion. |

---

## 3. Recommended Next Improvements

1. **Redis Caching Layer (Amazon ElastiCache):** Cache `GET /api/v1/categories`, `GET /api/v1/books` top sections, and `GET /api/v1/recommendations` with short TTLs to cut RDS read load at scale.
2. **Real Payment Gateway & Webhook Idempotency:** Integrate Razorpay/Stripe payment intents with idempotency keys on `POST /api/v1/payments`.
3. **Async Email / Notification Worker (Amazon SQS + SES):** Offload order confirmation, password reset, and shipment tracking emails from synchronous HTTP checkout requests.
4. **CDN + WAF:** Place Amazon CloudFront + AWS WAF in front of the React frontend and App Runner API for DDoS protection and edge caching.

---

## 4. Production Readiness Checklist

- [x] **Database Schema & Migrations:** Standalone PostgreSQL DDL scripts (`database/ddl/001..007`) + Flyway migrations (`V1..V5`) validated on startup.
- [x] **Security & Auth:** BCrypt password hashing, stateless JWT access/refresh tokens, RBAC (`GUEST`, `CUSTOMER`, `ADMIN`), CORS whitelist, no CVV persistence.
- [x] **Error Handling & Validation:** Bean Validation (`@Valid`) + RFC 7807 `ProblemDetail` (`GlobalExceptionHandler`) across all endpoints.
- [x] **API Contract & Docs:** OpenAPI 3.1 specification (`docs/api/openapi.yaml`) + live Swagger UI (`/swagger-ui.html`).
- [x] **Automated Test & Coverage Gate:** End-to-end integration tests + unit edge-case tests + JaCoCo >= 80% line coverage check (`mvn verify`).
- [x] **Containerization:** Multi-stage Dockerfiles for backend & frontend + local `docker-compose.yml` with PostgreSQL healthchecks.
- [x] **Cloud & CI/CD:** AWS CloudFormation template (`bookworm-aws.yaml`) + GitHub Actions CI/CD workflow (`.github/workflows/ci-cd.yml`).
- [ ] **Pre-Launch Operational Step:** Configure `AWS_ROLE_ARN` and `SONAR_TOKEN` secrets in GitHub repository settings and deploy CloudFormation stack with live RDS credentials.
