# Prompt 20 — AWS Deployment Architecture & Resource List

**Target Cloud:** Amazon Web Services (AWS)  
**Template:** [bookworm-aws.yaml](file:///C:/Users/Nikhil%20Solankhi/Documents/IBM%20project%20task/bookworm/infra/cloudformation/bookworm-aws.yaml)

---

## 1. AWS Architecture Diagram

```mermaid
flowchart TB
    Users["Shoppers / Admin Browser"] -->|"HTTPS"| Frontend["React SPA (ECR + App Runner / CloudFront)"]
    Frontend -->|"/api/v1/* (HTTPS)"| AppRunner["AWS App Runner (bookworm-backend)"]
    ECR["Amazon ECR (Image Registry)"] -->|"Pull Container Image"| AppRunner
    AppRunner -->|"VPC Connector (Port 5432)"| RDS["Amazon RDS PostgreSQL 16 (Multi-AZ, Encrypted)"]
    AppRunner -->|"Inject Runtime Secrets"| Secrets["AWS Secrets Manager (DB Creds + JWT Secret)"]
    AppRunner -->|"Logs & Metrics"| CW["Amazon CloudWatch (30-Day Retention)"]
    AppRunner -->|"Distributed Traces"| XRay["AWS X-Ray"]
```

---

## 2. AWS Resource List

| # | Service | Resource Name / Purpose | Configuration Highlights |
|---|---|---|---|
| 1 | **Amazon VPC** | `bookworm-prod-vpc` + Private Subnets A/B | Isolated private subnets across 2 Availability Zones for RDS; egress security group rules |
| 2 | **Amazon ECR** | `bookworm-backend-prod`, `bookworm-frontend-prod` | Scan-on-push vulnerability scanning, AES-256 encryption, lifecycle policy keeping last 20 images |
| 3 | **AWS App Runner** | `bookworm-backend-prod` | 1 vCPU / 2 GB RAM, auto-scaling, `/actuator/health` check, VPC Connector egress to RDS |
| 4 | **Amazon RDS (PostgreSQL)** | `bookworm-prod-pg` (PostgreSQL 16.4) | `db.t4g.medium`, Multi-AZ failover, gp3 encrypted storage (50–200 GB autoscaling), 14-day backups, deletion protection |
| 5 | **AWS Secrets Manager** | `bookworm/prod/db-credentials`, `bookworm/prod/jwt-secret` | Auto-generated secrets injected securely into App Runner runtime environment |
| 6 | **Amazon CloudWatch** | `/aws/apprunner/bookworm-backend-prod` + RDS logs | Structured application & PostgreSQL logs with 30-day retention |
| 7 | **AWS X-Ray** | `bookworm-xray-prod` Observability Config | Native App Runner X-Ray vendor integration for end-to-end request tracing |
| 8 | **AWS IAM** | `AppRunnerEcrAccessRole`, `AppRunnerInstanceRole` | Least-privilege ECR pull + Secrets Manager read + X-Ray/CloudWatch write permissions |
