# 테이블오더 서비스 - 컴포넌트 의존관계

---

## 의존관계 매트릭스

| 호출자 ↓ / 대상 → | API Gateway | Auth Service | Store Service | Menu Service | Order Service |
|---|---|---|---|---|---|
| **API Gateway** | - | 의존 (토큰 검증) | - | - | - |
| **Auth Service** | - | - | - | - | - |
| **Store Service** | - | - | - | - | 의존 (주문 아카이빙) |
| **Menu Service** | - | - | - | - | - |
| **Order Service** | - | - | 의존 (세션 확인/시작) | - | - |

| 호출자 ↓ / 대상 → | Customer App | Admin App |
|---|---|---|
| **Customer App** | - | - |
| **Admin App** | - | - |

> Customer App과 Admin App은 API Gateway를 통해서만 백엔드 서비스에 접근합니다.

---

## 의존관계 다이어그램

```
+----------------+       +----------------+
| Customer App   |       |  Admin App     |
| (React Mobile) |       | (React Desktop)|
+-------+--------+       +-------+--------+
        |                         |
        +------------+------------+
                     |
              +------+------+
              | API Gateway  |
              | (Spring GW)  |
              +------+------+
                     |
        +------+-----+------+------+
        |      |      |      |      |
        v      v      v      v      v
   +------+ +-----+ +-----+ +-----+
   | Auth | |Store| |Menu | |Order|
   +------+ +--+--+ +-----+ +--+--+
               |                |
               +----> <---------+
          (세션 관리 상호 호출)
```

---

## 통신 패턴 상세

### 1. API Gateway → Auth Service (동기)
- **목적**: 모든 인증된 요청의 JWT 토큰 검증
- **빈도**: 모든 API 요청마다
- **실패 시**: 401 Unauthorized 반환
- **타임아웃**: 2초

### 2. Order Service → Store Service (동기)
- **목적**: 주문 생성 시 테이블 세션 확인 및 자동 시작
- **빈도**: 주문 생성 시
- **실패 시**: 주문 생성 실패, 에러 반환
- **타임아웃**: 3초

### 3. Store Service → Order Service (동기)
- **목적**: 테이블 이용 완료 시 주문 아카이빙 요청
- **빈도**: 이용 완료 처리 시
- **실패 시**: 이용 완료 실패, 에러 반환 (트랜잭션 롤백)
- **타임아웃**: 5초

### 4. Order Service → Admin App (비동기 SSE)
- **목적**: 실시간 주문 알림 (신규 주문, 상태 변경, 삭제)
- **빈도**: 주문 이벤트 발생 시
- **실패 시**: SSE 연결 재시도 (클라이언트 측)
- **지연**: 2초 이내

---

## 서비스 독립성 분석

| 서비스 | 독립 배포 가능 | 의존 서비스 | 비고 |
|---|---|---|---|
| Auth Service | ✅ | 없음 | 완전 독립 |
| Menu Service | ✅ | 없음 | 완전 독립 |
| Store Service | ⚠️ | Order Service | 이용 완료 시 Order Service 호출 필요 |
| Order Service | ⚠️ | Store Service | 주문 생성 시 Store Service 호출 필요 |
| API Gateway | ⚠️ | Auth Service | 토큰 검증 시 Auth Service 호출 필요 |

---

## 데이터 흐름

### 주문 생성 데이터 흐름
```
Customer App
  |
  | POST /api/stores/{storeId}/orders
  | Body: {tableId, sessionId, items: [{menuId, menuName, quantity, unitPrice}], totalAmount}
  |
  v
API Gateway (JWT 검증)
  |
  v
Order Service
  |-- 세션 확인 --> Store Service (GET /internal/sessions/{sessionId})
  |-- 주문 저장 --> order_db
  |-- SSE 발행 --> Admin App
  |
  v
Response: {orderId, orderNumber, status: "PENDING", createdAt}
```
