# Unit 1: 기반 서비스 - NFR Design Patterns

---

## 1. 인증/인가 패턴

### Pattern: Token-Based Authentication (JWT)
- **적용 위치**: Auth Service (발급), API Gateway (검증)
- **구현**:
  - Auth Service에서 JWT 토큰 생성 (HS256, 공유 시크릿 키)
  - API Gateway의 `JwtAuthenticationFilter`에서 모든 요청의 토큰 검증
  - 검증 성공 시 Claims를 요청 헤더에 주입 (X-User-Id, X-Store-Id, X-Role)
  - 다운스트림 서비스는 헤더에서 인증 정보 추출 (토큰 재검증 불필요)
- **시크릿 키 관리**: AWS Secrets Manager 또는 환경 변수

### Pattern: Role-Based Access Control (RBAC)
- **적용 위치**: 각 서비스의 Controller/Service 레이어
- **구현**:
  - JWT Claims에 `role` 필드 포함 (OWNER/STAFF)
  - Spring Security `@PreAuthorize` 어노테이션으로 메서드 레벨 권한 검증
  - 커스텀 `RoleCheckInterceptor`로 API 레벨 권한 검증
  - OWNER 전용 API: 주문 수량 하향 변경, 주문 삭제, 메뉴 관리, 테이블 초기 설정

### Pattern: Brute-Force Protection
- **적용 위치**: Auth Service
- **구현**:
  - `LoginAttempt` 테이블에 시도 기록
  - 슬라이딩 윈도우 방식: 최근 30분 내 실패 횟수 카운트
  - 5회 초과 시 423 Locked 응답
  - 성공 로그인 시 해당 사용자의 실패 기록 리셋

---

## 2. 복원력 패턴 (Resilience)

### Pattern: Circuit Breaker
- **적용 위치**: API Gateway → Auth Service, Store Service → Order Service
- **구현**: Resilience4j
- **설정**:
  - 실패율 임계값: 50%
  - 슬라이딩 윈도우: 10회 요청
  - Open 상태 대기 시간: 30초
  - Half-Open 허용 요청: 3회

### Pattern: Timeout
- **적용 위치**: 모든 서비스 간 REST 호출
- **설정**:
  - API Gateway → Auth Service: 2초
  - Store Service → Order Service: 5초
  - 기본 HTTP 클라이언트 타임아웃: 3초

### Pattern: Retry
- **적용 위치**: Store Service → Order Service (주문 아카이빙)
- **설정**:
  - 최대 재시도: 2회
  - 재시도 간격: 1초 (exponential backoff)
  - 재시도 대상: 5xx 에러, 타임아웃

### Pattern: Graceful Degradation
- **적용 위치**: API Gateway
- **구현**:
  - Auth Service 장애 시: 캐싱된 공개 키로 JWT 검증 시도
  - 서비스 장애 시: 503 Service Unavailable + 재시도 안내

---

## 3. 성능 패턴

### Pattern: Connection Pooling
- **적용 위치**: 모든 서비스의 DB 연결
- **구현**: HikariCP (Spring Boot 기본)
- **설정**:
  - 최소 커넥션: 5
  - 최대 커넥션: 20
  - 커넥션 타임아웃: 30초
  - 유휴 타임아웃: 600초

### Pattern: Request/Response Compression
- **적용 위치**: API Gateway
- **구현**: Spring Boot `server.compression.enabled=true`
- **대상**: JSON 응답 (1KB 이상)

---

## 4. 보안 패턴

### Pattern: Security Filter Chain
- **적용 위치**: API Gateway
- **필터 순서**:
  1. `AccessLoggingFilter` - 요청 로깅
  2. `RateLimitingFilter` - Rate Limiting 검사
  3. `CorsFilter` - CORS 정책 적용
  4. `SecurityHeaderFilter` - 보안 헤더 추가
  5. `JwtAuthenticationFilter` - JWT 토큰 검증
  6. `RequestRoutingFilter` - 서비스 라우팅

### Pattern: Defense in Depth
- **레이어 1**: API Gateway (Rate Limiting, CORS, 보안 헤더)
- **레이어 2**: JWT 토큰 검증 (인증)
- **레이어 3**: RBAC 권한 검증 (인가)
- **레이어 4**: 입력 검증 (Bean Validation)
- **레이어 5**: Parameterized Query (SQL Injection 방지)

### Pattern: Fail-Closed Error Handling
- **적용 위치**: 모든 서비스
- **구현**:
  - `@ControllerAdvice` 글로벌 에러 핸들러
  - 인증/인가 에러: 401/403 반환 (상세 정보 미노출)
  - 서버 에러: 500 + 일반 메시지 반환
  - 모든 에러 로깅 (correlationId 포함)

---

## 5. 로깅/모니터링 패턴

### Pattern: Structured Logging
- **적용 위치**: 모든 서비스
- **구현**: Logback JSON Encoder
- **로그 형식**:
```json
{
  "timestamp": "2026-04-30T10:00:00.000Z",
  "level": "INFO",
  "service": "auth-service",
  "correlationId": "uuid",
  "message": "Admin login successful",
  "userId": 1,
  "storeId": 1
}
```

### Pattern: Correlation ID Propagation
- **적용 위치**: API Gateway → 모든 다운스트림 서비스
- **구현**:
  - API Gateway에서 `X-Correlation-Id` 헤더 생성 (UUID)
  - 다운스트림 서비스에서 헤더 수신 및 로그에 포함
  - MDC (Mapped Diagnostic Context) 활용

### Pattern: Health Check
- **적용 위치**: 모든 서비스
- **구현**: Spring Boot Actuator `/actuator/health`
- **검사 항목**: DB 연결, 디스크 공간, 메모리
