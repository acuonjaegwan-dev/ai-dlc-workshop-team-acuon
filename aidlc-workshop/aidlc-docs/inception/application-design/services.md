# 테이블오더 서비스 - 서비스 정의 및 오케스트레이션

---

## 서비스 간 통신 패턴

### 통신 방식
- **동기 통신**: REST API (서비스 간 HTTP 호출)
- **비동기 통신**: SSE (Server-Sent Events, 관리자 대시보드 실시간 알림)
- **서비스 디스커버리**: Spring Cloud (Eureka 또는 직접 URL 설정)

### 통신 흐름

```
Client (Customer/Admin App)
        |
        v
  +-------------+
  | API Gateway  |  <-- JWT 검증, Rate Limiting, CORS, 보안 헤더
  +-------------+
        |
   +----+----+----+----+
   |    |    |    |    |
   v    v    v    v    v
 Auth Store Menu Order (SSE)
```

---

## 핵심 오케스트레이션 시나리오

### 시나리오 1: 고객 주문 생성
```
Customer App → API Gateway → Order Service
                                  |
                                  ├── 주문 데이터 저장
                                  ├── 세션 없으면 Store Service에 세션 시작 요청
                                  └── SSE 이벤트 발행 → Admin App (실시간 알림)
```

**흐름**:
1. Customer App이 주문 데이터를 API Gateway로 전송
2. API Gateway가 JWT 검증 후 Order Service로 라우팅
3. Order Service가 주문 저장
4. 첫 주문이면 Store Service에 세션 시작 요청 (동기 REST)
5. SSE 이벤트 발행하여 Admin App에 실시간 알림

### 시나리오 2: 테이블 이용 완료
```
Admin App → API Gateway → Store Service
                              |
                              ├── 세션 종료 처리
                              └── Order Service에 주문 아카이빙 요청
                                      |
                                      ├── 현재 주문 → OrderHistory 이동
                                      └── SSE 이벤트 발행 (테이블 리셋)
```

**흐름**:
1. Admin App이 이용 완료 요청을 API Gateway로 전송
2. Store Service가 세션 종료 처리
3. Store Service가 Order Service에 주문 아카이빙 요청 (동기 REST)
4. Order Service가 현재 주문을 OrderHistory로 이동
5. SSE 이벤트 발행하여 테이블 리셋 알림

### 시나리오 3: 관리자 주문 상태 변경
```
Admin App → API Gateway → Order Service
                              |
                              ├── 주문 상태 업데이트
                              └── SSE 이벤트 발행 → Admin App (대시보드 갱신)
                                                  → Customer App (주문 상태 갱신, 선택)
```

### 시나리오 4: 메뉴 이미지 업로드
```
Admin App → API Gateway → Menu Service
                              |
                              ├── 이미지 파일 → S3 업로드
                              └── 이미지 URL 저장 (DB)
```

### 시나리오 5: 관리자 실시간 모니터링
```
Admin App ←── SSE Stream ←── API Gateway ←── Order Service
                                                  |
                                                  ├── 신규 주문 이벤트
                                                  ├── 상태 변경 이벤트
                                                  └── 주문 삭제 이벤트
```

---

## 서비스별 데이터 소유권

| 서비스 | 소유 데이터 | 데이터베이스 |
|---|---|---|
| Auth Service | admin_users, login_attempts | auth_db (MySQL) |
| Store Service | stores, tables, table_sessions | store_db (MySQL) |
| Menu Service | categories, menus | menu_db (MySQL) |
| Order Service | orders, order_items, order_history | order_db (MySQL) |
| Notification Service | notification_history | notification_db (MySQL) |

> **Note**: 마이크로서비스 원칙에 따라 각 서비스는 자체 데이터베이스 스키마를 소유합니다.
> MVP 단계에서는 하나의 MySQL 인스턴스에 스키마를 분리하여 운영할 수 있습니다.

---

## 서비스 간 API 호출 정리

| 호출자 | 대상 | API | 시점 |
|---|---|---|---|
| Order Service | Store Service | `GET /api/stores/{storeId}/tables/{tableId}/session` | 주문 생성 시 세션 확인 |
| Order Service | Store Service | `POST /internal/sessions/start` | 첫 주문 시 세션 자동 시작 |
| Store Service | Order Service | `POST /internal/orders/archive` | 이용 완료 시 주문 아카이빙 |
| Order Service | Notification Service | `POST /internal/notifications/order-change` | 주문 수량 변경 시 이메일 알림 |
| API Gateway | Auth Service | `GET /api/auth/validate` | 모든 요청의 JWT 검증 |

> **Note**: `/internal/` 경로는 서비스 간 내부 통신용으로, API Gateway를 통하지 않고 직접 호출합니다.
