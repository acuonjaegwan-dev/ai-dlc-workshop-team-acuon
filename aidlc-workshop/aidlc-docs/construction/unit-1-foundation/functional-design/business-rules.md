# Unit 1: 기반 서비스 - 비즈니스 규칙

---

## Auth Service 비즈니스 규칙

### BR-AUTH-01: 관리자 로그인
- 매장 식별자(storeId) + 사용자명(username) + 비밀번호(password) 조합으로 인증
- 비밀번호는 bcrypt로 검증
- 인증 성공 시 JWT 토큰 발급 (claims: userId, storeId, role, exp)
- JWT 만료 시간: 16시간

### BR-AUTH-02: 로그인 시도 제한 (Brute-Force 방지)
- 동일 storeId + username 조합으로 5회 연속 실패 시 계정 잠금
- 잠금 시간: 30분
- 잠금 해제 후 시도 횟수 리셋
- 성공 로그인 시 실패 횟수 리셋

### BR-AUTH-03: 역할 기반 접근 제어 (RBAC)
- **OWNER**: 모든 관리 기능 접근 가능
  - 주문 삭제, 주문 수량 상향/하향 변경, 테이블 관리, 메뉴 관리, 직원 계정 관리
- **STAFF**: 제한된 관리 기능
  - 주문 모니터링, 주문 상태 변경, 주문 수량 상향 변경, 테이블 이용 완료
  - **불가**: 주문 수량 하향 변경, 주문 삭제, 메뉴 관리, 직원 계정 관리

### BR-AUTH-04: 테이블 태블릿 인증
- 매장 식별자(storeId) + 테이블 번호(tableNumber) + 비밀번호(password) 조합으로 인증
- 인증 성공 시 테이블 전용 JWT 토큰 발급 (claims: storeId, tableId, type=TABLE)
- 테이블 토큰 만료 시간: 16시간
- 태블릿 로컬 스토리지에 토큰 저장하여 자동 로그인

### BR-AUTH-05: 토큰 검증
- 모든 API 요청에서 JWT 토큰 서명, 만료, 발급자 검증
- 만료된 토큰: 401 Unauthorized 반환
- 유효하지 않은 토큰: 401 Unauthorized 반환
- 권한 부족: 403 Forbidden 반환

### BR-AUTH-06: 비밀번호 정책
- 최소 8자 이상
- bcrypt 해싱 (cost factor: 12)
- 평문 비밀번호는 절대 저장/로깅하지 않음

---

## Store Service 비즈니스 규칙

### BR-STORE-01: 매장 관리
- 매장은 고유한 사업자 번호를 가짐
- 매장 비활성화 시 해당 매장의 모든 테이블도 비활성화

### BR-STORE-02: 테이블 관리
- 테이블 번호는 매장 내에서 고유 (storeId + tableNumber UNIQUE)
- 테이블 생성 시 TableCredential도 함께 생성
- 테이블 삭제 시 활성 세션이 있으면 삭제 불가

### BR-STORE-03: 테이블 세션 라이프사이클
- **세션 시작**: 해당 테이블의 첫 주문 생성 시 자동으로 새 세션 시작
  - 기존 ACTIVE 세션이 없을 때만 새 세션 생성
  - 세션 토큰: UUID v4 생성
  - 상태: ACTIVE
- **세션 종료 (이용 완료)**: 관리자가 명시적으로 "이용 완료" 처리
  - 상태: ACTIVE → COMPLETED
  - completedAt 기록
  - Order Service에 해당 세션의 주문 아카이빙 요청
  - 아카이빙 완료 후 테이블 현재 주문 목록 및 총 주문액 0으로 리셋
- **새 세션**: 이전 세션 COMPLETED 후, 다음 첫 주문 시 새 ACTIVE 세션 자동 생성

### BR-STORE-04: 이용 완료 처리 순서
1. 관리자가 이용 완료 요청
2. 확인 팝업 표시 (프론트엔드)
3. 세션 상태를 COMPLETED로 변경
4. Order Service에 주문 아카이빙 요청 (동기 REST)
5. 아카이빙 성공 시: 성공 피드백
6. 아카이빙 실패 시: 세션 상태 롤백 (ACTIVE), 실패 피드백

---

## API Gateway 비즈니스 규칙

### BR-GW-01: 라우팅 규칙
| 경로 패턴 | 대상 서비스 | 인증 필요 |
|---|---|---|
| `/api/auth/**` | Auth Service | 로그인/테이블 인증은 불필요, 나머지 필요 |
| `/api/stores/{storeId}/tables/**` | Store Service | 필요 |
| `/api/stores/{storeId}/menus/**` | Menu Service | 조회는 테이블 토큰, 관리는 관리자 토큰 |
| `/api/stores/{storeId}/categories/**` | Menu Service | 조회는 테이블 토큰, 관리는 관리자 토큰 |
| `/api/stores/{storeId}/orders/**` | Order Service | 필요 |

### BR-GW-02: Rate Limiting
- 공개 엔드포인트 (로그인): IP당 분당 20회
- 인증된 엔드포인트: 사용자당 분당 100회
- 초과 시 429 Too Many Requests 반환

### BR-GW-03: 보안 헤더 (SECURITY-04)
- Content-Security-Policy: default-src 'self'
- Strict-Transport-Security: max-age=31536000; includeSubDomains
- X-Content-Type-Options: nosniff
- X-Frame-Options: SAMEORIGIN (태블릿 프레이밍 허용)
- Referrer-Policy: strict-origin-when-cross-origin

### BR-GW-04: CORS 정책 (SECURITY-08)
- 허용 Origin: Customer App, Admin App 도메인만 명시적 허용
- 와일드카드(*) 사용 금지
- Credentials 허용
