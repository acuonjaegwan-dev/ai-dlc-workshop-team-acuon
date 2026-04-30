# Integration Test Instructions - 테이블오더 서비스

## 환경 설정
```bash
docker-compose up -d
# 모든 서비스 시작 대기 (약 60초)
```

## 통합 테스트 시나리오

### Scenario 1: 관리자 로그인 → 주문 모니터링 플로우
1. POST `/api/auth/admin/login` → JWT 토큰 획득
2. GET `/api/stores/{storeId}/orders/stream` → SSE 연결 확인
3. 주문 생성 시 SSE 이벤트 수신 확인

### Scenario 2: 고객 주문 생성 플로우
1. POST `/api/auth/table/login` → 테이블 토큰 획득
2. GET `/api/stores/{storeId}/menus` → 메뉴 목록 조회
3. POST `/api/stores/{storeId}/orders` → 주문 생성
4. 세션 자동 시작 확인 (Store Service 연동)

### Scenario 3: 테이블 이용 완료 플로우
1. POST `/api/stores/{storeId}/tables/{tableId}/session/complete` → 이용 완료
2. 주문 아카이빙 확인 (Order Service 연동)
3. GET `/api/stores/{storeId}/tables/{tableId}/orders/history` → 과거 이력 확인

### Scenario 4: 주문 수량 변경 RBAC 플로우
1. STAFF 토큰으로 수량 하향 변경 시도 → 403 Forbidden 확인
2. OWNER 토큰으로 수량 하향 변경 → 성공 확인
3. Notification Service 이메일 알림 이력 확인

### Scenario 5: API Gateway 인증 필터 플로우
1. 토큰 없이 보호된 API 호출 → 401 Unauthorized 확인
2. 유효한 토큰으로 API 호출 → 200 OK 확인
3. 만료된 토큰으로 API 호출 → 401 Unauthorized 확인

## 실행 방법
```bash
# curl 기반 수동 통합 테스트
# 1. 관리자 로그인
curl -X POST http://localhost:8080/api/auth/admin/login \
  -H "Content-Type: application/json" \
  -d '{"storeId": 1, "username": "admin", "password": "password123"}'

# 2. 메뉴 조회 (토큰 필요)
curl http://localhost:8080/api/stores/1/menus \
  -H "Authorization: Bearer {TOKEN}"

# 3. 주문 생성
curl -X POST http://localhost:8080/api/stores/1/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {TOKEN}" \
  -d '{"tableId": 1, "items": [{"menuId": 1, "menuName": "김치찌개", "quantity": 2, "unitPrice": 9000}]}'
```

## 정리
```bash
docker-compose down -v
```
