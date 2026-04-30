# Unit 1: 기반 서비스 - NFR Requirements

---

## 1. 성능 (Performance)

### NFR-PERF-01: API 응답 시간
| 엔드포인트 | 목표 응답 시간 | 비고 |
|---|---|---|
| 관리자 로그인 | 500ms 이내 | bcrypt 검증 포함 |
| 테이블 인증 | 300ms 이내 | bcrypt 검증 포함 |
| JWT 토큰 검증 (Gateway) | 50ms 이내 | 서명 검증만 |
| 테이블 세션 조회 | 200ms 이내 | DB 조회 |
| 테이블 이용 완료 | 1000ms 이내 | Order Service 연동 포함 |

### NFR-PERF-02: 처리량 (Throughput)
- API Gateway: 초당 500 요청 처리 가능
- Auth Service: 초당 100 인증 요청 처리 가능
- Store Service: 초당 200 요청 처리 가능

---

## 2. 확장성 (Scalability)

### NFR-SCALE-01: 수평 확장
- 각 서비스는 독립적으로 수평 확장 가능 (stateless 설계)
- API Gateway: 다중 인스턴스 + ALB (Application Load Balancer)
- Auth Service: 다중 인스턴스 (JWT는 stateless)
- Store Service: 다중 인스턴스

### NFR-SCALE-02: 동시 접속 규모
- 5개 이상 매장, 100개 이상 테이블 동시 접속 지원
- 매장당 관리자 최대 10명 동시 접속
- Connection Pool: 서비스당 최대 20개 DB 커넥션

---

## 3. 가용성 (Availability)

### NFR-AVAIL-01: 서비스 가용성
- 목표: 99.9% 가용성 (월간 다운타임 43분 이내)
- API Gateway: 다중 인스턴스로 단일 장애점 제거
- Auth Service: 토큰 캐싱으로 일시적 장애 대응

### NFR-AVAIL-02: 장애 대응
- Circuit Breaker 패턴 적용 (Auth → Store 간 호출)
- 헬스체크 엔드포인트: `/actuator/health`
- Graceful shutdown 지원

---

## 4. 보안 (Security)

### NFR-SEC-01: 인증/인가 (SECURITY-08, SECURITY-12)
- JWT 토큰 기반 인증 (HS256 또는 RS256)
- RBAC: OWNER/STAFF 역할 기반 접근 제어
- 비밀번호: bcrypt 해싱 (cost factor 12)
- 로그인 시도 제한: 5회 실패 → 30분 잠금

### NFR-SEC-02: 통신 보안 (SECURITY-01)
- 모든 통신 HTTPS (TLS 1.2+)
- 서비스 간 내부 통신도 TLS 적용
- DB 연결: SSL/TLS 강제

### NFR-SEC-03: HTTP 보안 헤더 (SECURITY-04)
- CSP, HSTS, X-Content-Type-Options, X-Frame-Options, Referrer-Policy 설정

### NFR-SEC-04: Rate Limiting (SECURITY-11)
- 로그인 엔드포인트: IP당 분당 20회
- 인증된 엔드포인트: 사용자당 분당 100회

### NFR-SEC-05: 입력 검증 (SECURITY-05)
- Bean Validation (Jakarta Validation) 사용
- 모든 API 파라미터 타입/길이/형식 검증
- SQL Injection 방지: JPA Parameterized Query

### NFR-SEC-06: 에러 처리 (SECURITY-09, SECURITY-15)
- 프로덕션 에러 응답: 스택 트레이스 미노출
- 글로벌 에러 핸들러 (@ControllerAdvice)
- Fail-closed 원칙: 에러 시 접근 거부

---

## 5. 로깅/모니터링 (Observability)

### NFR-LOG-01: 구조화된 로깅 (SECURITY-03)
- SLF4J + Logback
- JSON 형식 로그 출력
- 필수 필드: timestamp, correlationId, level, message, service
- 민감 정보(비밀번호, 토큰) 로깅 금지

### NFR-LOG-02: 접근 로깅 (SECURITY-02)
- API Gateway에서 모든 요청/응답 접근 로그 기록
- 로그 필드: timestamp, method, path, status, responseTime, clientIp, userId

### NFR-LOG-03: 보안 이벤트 알림 (SECURITY-14)
- 로그인 실패 반복 시 알림
- 권한 위반 시도 시 알림
- 로그 보존: 최소 90일

---

## 6. 유지보수성 (Maintainability)

### NFR-MAINT-01: 코드 품질
- 레이어드 아키텍처: Controller → Service → Repository
- 인터페이스 기반 설계 (DI/IoC)
- 단위 테스트 커버리지 목표: 80% 이상

### NFR-MAINT-02: 설정 관리
- 환경별 설정 분리 (application-{profile}.yml)
- 민감 정보: 환경 변수 또는 AWS Secrets Manager
- 하드코딩된 자격증명 금지 (SECURITY-12)
