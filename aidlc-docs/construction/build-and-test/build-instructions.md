# Build Instructions - 테이블오더 서비스

## Prerequisites
- **Java**: JDK 17+
- **Gradle**: 8.x (Gradle Wrapper 포함)
- **Node.js**: 18+ (프론트엔드)
- **Docker**: Docker Desktop (로컬 MySQL)
- **MySQL**: 8.0+ (Docker 또는 로컬 설치)

## 환경 변수
```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_USERNAME=root
export DB_PASSWORD=rootpassword
export JWT_SECRET=localDevSecretKeyMustBeAtLeast256BitsLongForHmacSha2024
```

## Build Steps

### 1. 데이터베이스 시작 (Docker)
```bash
docker-compose up -d mysql
# MySQL 준비 대기 (약 30초)
```

### 2. 백엔드 빌드 (전체)
```bash
./gradlew clean build
```

### 3. 개별 서비스 빌드
```bash
./gradlew :auth-service:build
./gradlew :store-service:build
./gradlew :menu-service:build
./gradlew :order-service:build
./gradlew :notification-service:build
./gradlew :api-gateway:build
```

### 4. 프론트엔드 빌드
```bash
# Customer App
cd customer-app && npm install && npm run build

# Admin App
cd admin-app && npm install && npm run build
```

### 5. Docker Compose 전체 실행
```bash
docker-compose up -d
```

## 서비스 포트
| 서비스 | 포트 |
|---|---|
| API Gateway | 8080 |
| Auth Service | 8081 |
| Store Service | 8082 |
| Menu Service | 8083 |
| Order Service | 8084 |
| Notification Service | 8085 |
| Customer App | 3000 |
| Admin App | 3001 |
| MySQL | 3306 |

## 빌드 검증
```bash
# 헬스체크
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health
```
