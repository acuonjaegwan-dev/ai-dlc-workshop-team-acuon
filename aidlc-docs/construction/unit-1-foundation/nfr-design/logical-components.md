# Unit 1: 기반 서비스 - Logical Components

---

## 1. Auth Service 논리 컴포넌트

```
+--------------------------------------------------+
| Auth Service                                      |
|                                                   |
| +-------------+  +------------------+             |
| | AuthController|  | TokenController  |             |
| +------+------+  +--------+---------+             |
|        |                   |                       |
| +------+-------------------+------+               |
| |         AuthService             |               |
| +------+---------+--------+------+               |
|        |         |        |                       |
| +------+--+ +----+----+ ++--------+              |
| |TokenSvc | |LoginSvc | |PasswordSvc|            |
| +---------+ +---------+ +-----------+            |
|        |         |                                |
| +------+---------+------+                        |
| |    JPA Repositories    |                        |
| | AdminUserRepo          |                        |
| | LoginAttemptRepo       |                        |
| | TableCredentialRepo    |                        |
| +------------------------+                        |
|        |                                          |
| +------+------+                                   |
| |  auth_db    |                                   |
| |  (MySQL)    |                                   |
| +-------------+                                   |
+--------------------------------------------------+
```

### 컴포넌트 상세

| 컴포넌트 | 책임 |
|---|---|
| **AuthController** | 관리자 로그인/로그아웃, 테이블 인증 REST API |
| **TokenController** | 토큰 갱신, 토큰 검증 REST API |
| **AuthService** | 인증 비즈니스 로직 오케스트레이션 |
| **TokenService** | JWT 토큰 생성, 검증, 파싱 |
| **LoginAttemptService** | 로그인 시도 기록, brute-force 검사 |
| **PasswordService** | bcrypt 해싱, 비밀번호 검증 |
| **AdminUserRepository** | 관리자 계정 DB 접근 |
| **LoginAttemptRepository** | 로그인 시도 기록 DB 접근 |
| **TableCredentialRepository** | 테이블 인증 정보 DB 접근 |

---

## 2. Store Service 논리 컴포넌트

```
+--------------------------------------------------+
| Store Service                                     |
|                                                   |
| +---------------+  +-------------------+          |
| |StoreController|  |TableController    |          |
| +-------+-------+  +--------+----------+          |
|         |                    |                     |
|         |          +---------+---------+           |
|         |          |TableSessionCtrl   |           |
|         |          +---------+---------+           |
|         |                    |                     |
| +-------+--------------------+------+             |
| |            Service Layer          |             |
| | StoreService                      |             |
| | TableService                      |             |
| | TableSessionService               |             |
| +-------+---------+--------+-------+             |
|         |         |        |                      |
| +-------+---------+--------+------+              |
| |       JPA Repositories          |              |
| | StoreRepo | TableRepo           |              |
| | TableSessionRepo                |              |
| +------------------+--------------+              |
|                    |                              |
|            +-------+------+                       |
|            |  store_db    |                       |
|            |  (MySQL)     |                       |
|            +--------------+                       |
|                                                   |
| +------------------+                              |
| | OrderServiceClient| (Feign → Order Service)    |
| +------------------+                              |
+--------------------------------------------------+
```

### 컴포넌트 상세

| 컴포넌트 | 책임 |
|---|---|
| **StoreController** | 매장 정보 조회 REST API |
| **TableController** | 테이블 CRUD REST API |
| **TableSessionController** | 세션 조회, 이용 완료 REST API |
| **StoreService** | 매장 비즈니스 로직 |
| **TableService** | 테이블 CRUD 비즈니스 로직 |
| **TableSessionService** | 세션 시작/종료, 이용 완료 처리 |
| **OrderServiceClient** | Order Service REST 호출 (Feign Client) |
| **StoreRepository** | 매장 DB 접근 |
| **TableRepository** | 테이블 DB 접근 |
| **TableSessionRepository** | 세션 DB 접근 |

---

## 3. API Gateway 논리 컴포넌트

```
+--------------------------------------------------+
| API Gateway                                       |
|                                                   |
| +------ Filter Chain (순서대로) ------+           |
| |                                     |           |
| | 1. AccessLoggingFilter              |           |
| | 2. CorrelationIdFilter              |           |
| | 3. RateLimitingFilter (Bucket4j)    |           |
| | 4. CorsFilter                       |           |
| | 5. SecurityHeaderFilter             |           |
| | 6. JwtAuthenticationFilter          |           |
| |                                     |           |
| +-------------------------------------+           |
|         |                                         |
| +-------+--------+                               |
| | RoutingConfig   |                               |
| | /api/auth/**  → Auth Service                   |
| | /api/stores/** → Store/Menu/Order Service      |
| +----------------+                               |
|                                                   |
| +------------------+  +-------------------+       |
| | AuthServiceClient|  | CircuitBreaker    |       |
| | (토큰 검증)      |  | (Resilience4j)    |       |
| +------------------+  +-------------------+       |
+--------------------------------------------------+
```

### 컴포넌트 상세

| 컴포넌트 | 책임 |
|---|---|
| **AccessLoggingFilter** | 요청/응답 접근 로그 기록 |
| **CorrelationIdFilter** | X-Correlation-Id 헤더 생성/전파 |
| **RateLimitingFilter** | IP/사용자 기반 Rate Limiting (Bucket4j) |
| **CorsFilter** | CORS 정책 적용 (허용 Origin 제한) |
| **SecurityHeaderFilter** | HTTP 보안 헤더 설정 (CSP, HSTS 등) |
| **JwtAuthenticationFilter** | JWT 토큰 검증, Claims 헤더 주입 |
| **RoutingConfig** | 서비스별 라우팅 규칙 설정 |
| **CircuitBreakerConfig** | Resilience4j Circuit Breaker 설정 |

---

## 4. 공통 인프라 컴포넌트

### 글로벌 에러 핸들러
- `GlobalExceptionHandler` (@ControllerAdvice)
- 모든 서비스에 공통 적용
- 에러 응답 형식 통일: `{error, message, timestamp, correlationId}`
- 스택 트레이스 미노출 (프로덕션)

### 헬스체크
- Spring Boot Actuator `/actuator/health`
- 커스텀 헬스 인디케이터: DB 연결 상태

### 설정 관리
- `application.yml`: 공통 설정
- `application-local.yml`: 로컬 개발 환경
- `application-prod.yml`: 프로덕션 환경
- 민감 정보: 환경 변수 (`${DB_PASSWORD}`, `${JWT_SECRET}`)
