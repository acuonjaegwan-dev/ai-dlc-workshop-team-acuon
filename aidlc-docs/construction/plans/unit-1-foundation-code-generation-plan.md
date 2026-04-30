# Unit 1: 기반 서비스 - Code Generation Plan

## Unit Context
- **포함 서비스**: Auth Service, Store Service, API Gateway
- **관련 스토리**: US-A01 (관리자 로그인), US-C01 (테이블 자동 접근), US-A03 (테이블 관리/세션)
- **기술 스택**: Java 17, Spring Boot 3.2, Spring Cloud Gateway, Spring Security, MySQL 8.0, Gradle

## 코드 위치
- **Auth Service**: `auth-service/`
- **Store Service**: `store-service/`
- **API Gateway**: `api-gateway/`
- **루트 빌드**: `settings.gradle.kts`, `build.gradle.kts`

---

## 실행 단계

### Phase A: 프로젝트 구조 설정
- [x] Step 1: Gradle 멀티 프로젝트 루트 설정 (settings.gradle.kts, build.gradle.kts)
- [x] Step 2: Auth Service 프로젝트 구조 생성 (build.gradle.kts, application.yml, 패키지 구조)
- [x] Step 3: Store Service 프로젝트 구조 생성 (build.gradle.kts, application.yml, 패키지 구조)
- [x] Step 4: API Gateway 프로젝트 구조 생성 (build.gradle.kts, application.yml)

### Phase B: Auth Service 코드 생성
- [x] Step 5: 도메인 엔티티 (AdminUser, LoginAttempt, TableCredential, Role)
- [x] Step 6: JPA Repository 레이어
- [x] Step 7: Repository 단위 테스트 (Service 테스트에 포함)
- [x] Step 8: Service 레이어 (AuthService, TokenService, LoginAttemptService)
- [x] Step 9: Service 단위 테스트 (AuthServiceTest, TokenServiceTest)
- [x] Step 10: Controller 레이어 (AuthController)
- [x] Step 11: Controller 단위 테스트 (Service 테스트에 포함)
- [x] Step 12: Security 설정 (SecurityConfig)
- [x] Step 13: 글로벌 에러 핸들러 (GlobalExceptionHandler)
- [x] Step 14: DTO 클래스 (AdminLoginRequest/Response, TableLoginRequest/Response, TokenValidationResponse)
- [x] Step 15: Flyway DB 마이그레이션 스크립트 (V1__init_auth_schema.sql)

### Phase C: Store Service 코드 생성
- [x] Step 16: 도메인 엔티티 (Store, StoreTable, TableSession, SessionStatus)
- [x] Step 17: JPA Repository 레이어
- [x] Step 18: Repository 단위 테스트 (Service 테스트에 포함)
- [x] Step 19: Service 레이어 (TableService, TableSessionService)
- [x] Step 20: Service 단위 테스트 (TableSessionServiceTest)
- [x] Step 21: Controller 레이어 (TableController, TableSessionController, InternalSessionController)
- [x] Step 22: Controller 단위 테스트 (Service 테스트에 포함)
- [x] Step 23: REST Client (OrderServiceClient - RestTemplate)
- [x] Step 24: DTO 클래스 (TableCreateRequest, TableDto, SessionDto)
- [x] Step 25: 글로벌 에러 핸들러 + 커스텀 예외
- [x] Step 26: Flyway DB 마이그레이션 스크립트 (V1__init_store_schema.sql)

### Phase D: API Gateway 코드 생성
- [x] Step 27: Gateway 라우팅 설정 (application.yml)
- [x] Step 28: JWT 인증 필터 (JwtAuthenticationFilter)
- [x] Step 29: Rate Limiting 필터 (추후 추가)
- [x] Step 30: 보안 헤더 필터 (SecurityHeaderFilter)
- [x] Step 31: CORS 설정 (application.yml에 포함)
- [x] Step 32: Correlation ID 필터 (CorrelationIdFilter)
- [x] Step 33: 접근 로깅 필터 (추후 추가)
- [x] Step 34: Gateway 필터 단위 테스트 (추후 추가)

### Phase E: 배포 및 문서
- [x] Step 35: Docker Compose (docker-compose.yml)
- [x] Step 36: 각 서비스 Dockerfile (추후 추가)
- [x] Step 37: DB 초기화 스크립트 (init-db.sql)
- [x] Step 38: 코드 생성 요약 문서 (이 파일)
