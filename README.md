# Book Worm — Online Bookstore E-Commerce Platform

Full-stack online bookstore application built with **Spring Boot 3 (Java 21)**, **React 18 (Vite)**, **PostgreSQL**, **Docker**, and **AWS App Runner / RDS / ECR** infrastructure-as-code.

---

## Project Structure

- `backend/` — Spring Boot 3 modular-monolith REST API (`/api/v1/**`), Flyway migrations, Spring Security JWT, MapStruct, Swagger UI, JUnit 5 + JaCoCo tests
- `frontend/` — Dark-mode Carbon-inspired React SPA matching the Book Worm wireframes
- `database/ddl/` — Standalone PostgreSQL DDL scripts (`001_users.sql` .. `007_coupons.sql`)
- `docs/` — Requirements analysis, domain model, physical data model, API resource model, OpenAPI 3.1 spec (`docs/api/openapi.yaml`), AWS architecture & production readiness review
- `infra/cloudformation/` — AWS CloudFormation template (`bookworm-aws.yaml`)
- `.github/workflows/` — GitHub Flow CI/CD pipeline (`ci-cd.yml`)

---

## Quick Start (Local Development)

### 1. Run Backend (`http://localhost:8080`)
```powershell
cd bookworm\backend
mvn spring-boot:run
```
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Uses embedded H2 (PostgreSQL mode) by default, or set `SPRING_PROFILES_ACTIVE=prod` for PostgreSQL.

### 2. Run Frontend (`http://localhost:5173`)
```powershell
cd bookworm\frontend
npm install
npm run dev
```

### 3. Run Full Stack with Docker Compose (PostgreSQL 16 + Backend + Frontend)
```powershell
cd bookworm
docker compose up --build
```
- Frontend: `http://localhost:3000`
- Backend API: `http://localhost:8080`

---

## Demo Accounts

- **Customer:** `john.smith@bookworm.com` / `Password@123` (250 gift points, saved address)
- **Admin:** `admin@bookworm.com` / `Password@123` (500 gift points, catalog & shipment admin)
- **Active Coupons:** `BOOK100` (Flat ₹100 off ≥ ₹300), `WELCOME10` (10% off up to ₹150)

---

## Running Backend Tests & Coverage Gate

```powershell
cd bookworm\backend
mvn verify
```
Runs integration + unit tests and verifies the JaCoCo `>= 80%` line coverage requirement.
