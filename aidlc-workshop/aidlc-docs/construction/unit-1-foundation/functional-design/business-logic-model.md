# Unit 1: 기반 서비스 - 비즈니스 로직 모델

---

## 1. 관리자 로그인 플로우

```
입력: {storeId, username, password}
  |
  v
[1] 로그인 시도 횟수 확인
  |-- 5회 초과 & 30분 미경과 → 423 Locked 반환
  |
  v
[2] AdminUser 조회 (storeId + username)
  |-- 미존재 → 401 Unauthorized, 실패 기록
  |-- 비활성 → 401 Unauthorized, 실패 기록
  |
  v
[3] 비밀번호 검증 (bcrypt.matches)
  |-- 불일치 → 401 Unauthorized, 실패 기록
  |
  v
[4] JWT 토큰 생성
  |-- claims: {userId, storeId, username, role, type=ADMIN}
  |-- 만료: 16시간
  |
  v
[5] 로그인 성공 기록, 실패 횟수 리셋
  |
  v
출력: {token, expiresIn, role}
```

---

## 2. 테이블 태블릿 인증 플로우

```
입력: {storeId, tableNumber, password}
  |
  v
[1] StoreTable 조회 (storeId + tableNumber)
  |-- 미존재 → 401 Unauthorized
  |-- 비활성 → 401 Unauthorized
  |
  v
[2] TableCredential 조회 (tableId)
  |-- 미존재 → 401 Unauthorized
  |
  v
[3] 비밀번호 검증 (bcrypt.matches)
  |-- 불일치 → 401 Unauthorized
  |
  v
[4] 현재 활성 세션 조회 (tableId, status=ACTIVE)
  |-- 존재 → 기존 세션 정보 포함
  |-- 미존재 → 세션 없음 (첫 주문 시 자동 생성)
  |
  v
[5] JWT 토큰 생성
  |-- claims: {storeId, tableId, tableNumber, type=TABLE}
  |-- 만료: 16시간
  |
  v
출력: {token, expiresIn, tableId, tableNumber, activeSessionId}
```

---

## 3. JWT 토큰 검증 플로우 (API Gateway)

```
입력: Authorization Header (Bearer {token})
  |
  v
[1] 토큰 존재 확인
  |-- 없음 → 401 Unauthorized
  |
  v
[2] 토큰 파싱 및 서명 검증
  |-- 유효하지 않음 → 401 Unauthorized
  |
  v
[3] 만료 시간 확인
  |-- 만료됨 → 401 Unauthorized
  |
  v
[4] Claims 추출 (userId/tableId, storeId, role/type)
  |
  v
[5] 요청 헤더에 인증 정보 추가
  |-- X-User-Id, X-Store-Id, X-Role, X-Auth-Type
  |
  v
[6] 다운스트림 서비스로 라우팅
```

---

## 4. 테이블 세션 시작 플로우

```
입력: {storeId, tableId} (Order Service에서 호출)
  |
  v
[1] 현재 ACTIVE 세션 확인
  |-- 존재 → 기존 세션 반환
  |
  v
[2] 새 세션 생성
  |-- sessionToken: UUID.randomUUID()
  |-- status: ACTIVE
  |-- startedAt: now()
  |
  v
출력: {sessionId, sessionToken, status, startedAt}
```

---

## 5. 테이블 이용 완료 플로우

```
입력: {storeId, tableId} (관리자 요청)
  |
  v
[1] 권한 확인 (OWNER 또는 STAFF)
  |-- 권한 없음 → 403 Forbidden
  |
  v
[2] 현재 ACTIVE 세션 조회
  |-- 없음 → 400 Bad Request (활성 세션 없음)
  |
  v
[3] 세션 상태 변경: ACTIVE → COMPLETED
  |-- completedAt: now()
  |
  v
[4] Order Service에 주문 아카이빙 요청
  |-- POST /internal/orders/archive
  |-- body: {storeId, tableId, sessionId}
  |
  v
[5] 아카이빙 결과 확인
  |-- 성공 → 성공 응답
  |-- 실패 → 세션 상태 롤백 (COMPLETED → ACTIVE), 에러 반환
  |
  v
출력: {sessionId, status: COMPLETED, completedAt}
```

---

## 6. 테이블 초기 설정 플로우

```
입력: {storeId, tableNumber, password} (관리자 OWNER 요청)
  |
  v
[1] 권한 확인 (OWNER만)
  |-- STAFF → 403 Forbidden
  |
  v
[2] 테이블 번호 중복 확인 (storeId + tableNumber)
  |-- 중복 → 409 Conflict
  |
  v
[3] StoreTable 생성
  |-- tableNumber, isActive: true
  |
  v
[4] TableCredential 생성
  |-- password: bcrypt.hash(password)
  |
  v
출력: {tableId, tableNumber, createdAt}
```
