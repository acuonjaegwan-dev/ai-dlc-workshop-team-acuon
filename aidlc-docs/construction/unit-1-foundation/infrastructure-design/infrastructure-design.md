# Unit 1: 기반 서비스 - Infrastructure Design

---

## 1. AWS 인프라 서비스 매핑

| 논리 컴포넌트 | AWS 서비스 | 설정 | 비고 |
|---|---|---|---|
| **Auth Service** | Amazon ECS (Fargate) | 0.5 vCPU, 1GB RAM | 컨테이너 기반 |
| **Store Service** | Amazon ECS (Fargate) | 0.5 vCPU, 1GB RAM | 컨테이너 기반 |
| **API Gateway** | Amazon ECS (Fargate) | 0.5 vCPU, 1GB RAM | Spring Cloud Gateway |
| **auth_db** | Amazon RDS (MySQL 8.0) | db.t3.micro | 공유 RDS 인스턴스, 스키마 분리 |
| **store_db** | Amazon RDS (MySQL 8.0) | (동일 인스턴스) | 공유 RDS 인스턴스, 스키마 분리 |
| **로드밸런서** | Application Load Balancer (ALB) | HTTPS 443 | 단일 ALB, 경로 기반 라우팅 |
| **DNS** | Amazon Route 53 | - | 도메인 관리 |
| **시크릿 관리** | AWS Secrets Manager | - | DB 비밀번호, JWT 시크릿 키 |
| **로그** | Amazon CloudWatch Logs | 90일 보존 | 구조화된 JSON 로그 |
| **모니터링** | Amazon CloudWatch | - | 메트릭, 알람, 대시보드 |
| **컨테이너 레지스트리** | Amazon ECR | - | Docker 이미지 저장 |

> **Note**: MVP 단계에서는 비용 최적화를 위해 하나의 RDS 인스턴스에 스키마를 분리하여 운영합니다. 향후 트래픽 증가 시 서비스별 독립 RDS로 분리 가능합니다.

---

## 2. 네트워크 아키텍처

```
+----------------------------------------------------------+
|                        VPC (10.0.0.0/16)                  |
|                                                           |
|  +-- Public Subnet (10.0.1.0/24) ---+                    |
|  |                                    |                    |
|  |  +---------------------------+    |                    |
|  |  | ALB (Application LB)      |    |                    |
|  |  | - HTTPS:443               |    |                    |
|  |  | - HTTP:80 → HTTPS redirect|    |                    |
|  |  +------------+--------------+    |                    |
|  +---------------+------------------+                    |
|                  |                                        |
|  +-- Private Subnet (10.0.10.0/24) -+                    |
|  |               |                   |                    |
|  |  +------------+-------------+     |                    |
|  |  |                          |     |                    |
|  |  v            v             v     |                    |
|  | +--------+ +--------+ +--------+ |                    |
|  | |  Auth  | | Store  | |  API   | |                    |
|  | |Service | |Service | |Gateway | |                    |
|  | |Fargate | |Fargate | |Fargate | |                    |
|  | +--------+ +--------+ +--------+ |                    |
|  +-----------------------------------+                    |
|                  |                                        |
|  +-- Private Subnet (10.0.20.0/24) -+                    |
|  |               |                   |                    |
|  |  +------------+-------------+     |                    |
|  |  |    RDS MySQL (Multi-AZ)  |     |                    |
|  |  |    - auth_db schema      |     |                    |
|  |  |    - store_db schema     |     |                    |
|  |  +--------------------------+     |                    |
|  +-----------------------------------+                    |
|                                                           |
|  +-- NAT Gateway ----+                                   |
|  | (Private → Internet 아웃바운드)                        |
|  +--------------------+                                   |
+----------------------------------------------------------+
```

---

## 3. 보안 그룹 (Security Groups)

| 보안 그룹 | 인바운드 규칙 | 아웃바운드 규칙 |
|---|---|---|
| **sg-alb** | 0.0.0.0/0:443 (HTTPS), 0.0.0.0/0:80 (HTTP→redirect) | sg-ecs:8080 |
| **sg-ecs** | sg-alb:8080 (ALB에서만), sg-ecs:8080 (서비스 간) | sg-rds:3306, 0.0.0.0/0:443 (HTTPS 아웃바운드) |
| **sg-rds** | sg-ecs:3306 (ECS에서만) | 없음 |

> SECURITY-07 준수: deny-by-default, 최소 포트만 개방, Private Subnet에 DB 배치

---

## 4. RDS 설정 (SECURITY-01)

| 설정 | 값 |
|---|---|
| **엔진** | MySQL 8.0 |
| **인스턴스** | db.t3.micro (MVP) |
| **스토리지** | 20GB gp3, 암호화 at rest (AWS KMS) |
| **Multi-AZ** | Yes (가용성) |
| **백업** | 자동 백업 7일 보존 |
| **TLS** | 강제 (require_secure_transport=ON) |
| **접근** | Private Subnet, sg-rds만 허용 |

---

## 5. ECS Fargate 설정

| 서비스 | Task 정의 | 최소/최대 인스턴스 | Auto Scaling |
|---|---|---|---|
| Auth Service | 0.5 vCPU, 1GB RAM | 1 / 3 | CPU 70% 기준 |
| Store Service | 0.5 vCPU, 1GB RAM | 1 / 3 | CPU 70% 기준 |
| API Gateway | 0.5 vCPU, 1GB RAM | 2 / 5 | 요청 수 기준 |

---

## 6. CloudWatch 설정 (SECURITY-14)

### 로그 그룹
| 로그 그룹 | 보존 기간 | 소스 |
|---|---|---|
| `/ecs/auth-service` | 90일 | Auth Service 컨테이너 |
| `/ecs/store-service` | 90일 | Store Service 컨테이너 |
| `/ecs/api-gateway` | 90일 | API Gateway 컨테이너 |
| `/alb/access-logs` | 90일 | ALB 접근 로그 |

### 알람
| 알람 | 조건 | 액션 |
|---|---|---|
| 로그인 실패 급증 | 5분 내 50회 이상 | SNS 알림 |
| 서비스 에러율 | 5xx 비율 5% 초과 | SNS 알림 |
| RDS CPU | 80% 초과 5분 | SNS 알림 |
| ECS 태스크 비정상 | 헬스체크 실패 | 자동 재시작 |
