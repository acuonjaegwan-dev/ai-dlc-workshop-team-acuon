# Unit 1: 기반 서비스 - Deployment Architecture

---

## 1. 배포 파이프라인

```
Developer → Git Push → GitHub Actions CI/CD
                            |
                +-----------+-----------+
                |                       |
           Build & Test            Docker Build
           (Gradle)                (Dockerfile)
                |                       |
                v                       v
           Test Results            ECR Push
                                       |
                                       v
                                  ECS Deploy
                                  (Rolling Update)
```

---

## 2. Docker 설정

### Dockerfile (각 서비스 공통 패턴)
```dockerfile
FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app
COPY build/libs/*.jar app.jar
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
```

> SECURITY-10 준수: 고정 버전 베이스 이미지 (latest 미사용), 최소 런타임 이미지 (JRE only)

---

## 3. 환경별 설정

### 로컬 개발 환경
| 항목 | 설정 |
|---|---|
| DB | Docker Compose로 MySQL 로컬 실행 |
| 서비스 | 각 서비스 로컬 실행 (IDE) |
| 프로파일 | `application-local.yml` |
| JWT Secret | 로컬 고정값 (환경 변수) |

### 프로덕션 환경 (AWS)
| 항목 | 설정 |
|---|---|
| DB | RDS MySQL (Multi-AZ, 암호화) |
| 서비스 | ECS Fargate (Auto Scaling) |
| 프로파일 | `application-prod.yml` |
| JWT Secret | AWS Secrets Manager |
| HTTPS | ACM 인증서 + ALB |

---

## 4. Docker Compose (로컬 개발)

```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0.36
    environment:
      MYSQL_ROOT_PASSWORD: ${DB_ROOT_PASSWORD}
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
      - ./init-db.sql:/docker-entrypoint-initdb.d/init.sql

  auth-service:
    build: ./auth-service
    ports:
      - "8081:8080"
    environment:
      SPRING_PROFILES_ACTIVE: local
      DB_HOST: mysql
      JWT_SECRET: ${JWT_SECRET}
    depends_on:
      - mysql

  store-service:
    build: ./store-service
    ports:
      - "8082:8080"
    environment:
      SPRING_PROFILES_ACTIVE: local
      DB_HOST: mysql
    depends_on:
      - mysql

  api-gateway:
    build: ./api-gateway
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: local
      AUTH_SERVICE_URL: http://auth-service:8080
      STORE_SERVICE_URL: http://store-service:8080
    depends_on:
      - auth-service
      - store-service

volumes:
  mysql-data:
```

---

## 5. ALB 라우팅 규칙

| 우선순위 | 조건 | 대상 그룹 |
|---|---|---|
| 1 | Path: `/api/auth/*` | auth-service-tg (8080) |
| 2 | Path: `/api/stores/*/tables/*`, `/api/stores/*/session/*` | store-service-tg (8080) |
| 3 | Path: `/api/stores/*/menus/*`, `/api/stores/*/categories/*` | menu-service-tg (8080) |
| 4 | Path: `/api/stores/*/orders/*` | order-service-tg (8080) |
| 5 | Default | api-gateway-tg (8080) |

> **Note**: MVP에서는 API Gateway(Spring Cloud Gateway)가 라우팅을 담당합니다. ALB는 API Gateway로만 라우팅하고, API Gateway가 내부 서비스로 분배합니다.

---

## 6. IAM 역할 (SECURITY-06)

| 역할 | 권한 | 대상 |
|---|---|---|
| **ecs-task-role-auth** | Secrets Manager 읽기 (JWT Secret, DB Password) | Auth Service |
| **ecs-task-role-store** | Secrets Manager 읽기 (DB Password) | Store Service |
| **ecs-task-role-gateway** | Secrets Manager 읽기 (JWT Secret) | API Gateway |
| **ecs-execution-role** | ECR Pull, CloudWatch Logs 쓰기 | 모든 ECS Task |

> 최소 권한 원칙: 각 서비스는 필요한 리소스에만 접근 가능
