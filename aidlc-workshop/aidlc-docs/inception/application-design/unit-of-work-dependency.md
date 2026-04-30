# 테이블오더 서비스 - Unit of Work 의존관계

---

## 의존관계 매트릭스

| Unit ↓ 의존 → | Unit 1 (기반) | Unit 2 (메뉴) | Unit 3 (주문) | Unit 4 (프론트엔드) |
|---|---|---|---|---|
| **Unit 1: 기반 서비스** | - | - | - | - |
| **Unit 2: 메뉴 서비스** | 인증 의존 | - | - | - |
| **Unit 3: 주문 서비스** | 인증+세션 의존 | - | - | - |
| **Unit 4: 프론트엔드** | Gateway 의존 | API 의존 | API+SSE 의존 | - |

---

## 의존관계 상세

### Unit 1 → (의존 없음)
- Auth Service, Store Service, API Gateway는 외부 의존 없이 독립 구현 가능
- 단, API Gateway는 Auth Service의 토큰 검증 API에 의존 (같은 Unit 내부)

### Unit 2 → Unit 1
- Menu Service는 API Gateway를 통한 인증이 필요 (JWT 검증)
- 직접적인 서비스 간 REST 호출은 없음

### Unit 3 → Unit 1
- Order Service는 Store Service에 세션 확인/시작 REST 호출
- Store Service는 Order Service에 주문 아카이빙 REST 호출 (양방향)
- Notification Service는 Auth Service에서 OWNER 이메일 정보 조회

### Unit 4 → Unit 1, 2, 3
- Customer App: API Gateway를 통해 Menu, Order API 호출
- Admin App: API Gateway를 통해 Auth, Store, Menu, Order API 호출 + SSE 스트림

---

## 병렬 구현 가능 그룹

| Phase | Units | 조건 |
|---|---|---|
| Phase 1 | Unit 1 (기반 서비스) | 선행 조건 없음 |
| Phase 2 | Unit 2 (메뉴) + Unit 3 (주문) | Unit 1 완료 후 병렬 |
| Phase 3 | Unit 4 (프론트엔드) | Unit 1, 2, 3 완료 후 |

---

## 장애 격리 분석

| Unit 장애 | 영향 범위 | 대응 |
|---|---|---|
| Unit 1 (기반) 다운 | 전체 시스템 | 다중 인스턴스, Circuit Breaker |
| Unit 2 (메뉴) 다운 | 메뉴 조회/관리 불가 | 캐싱된 메뉴 표시 |
| Unit 3 (주문) 다운 | 주문 생성/조회 불가, 이메일 미발송 | 에러 메시지, 이메일 재시도 큐 |
| Unit 4 (프론트엔드) 다운 | UI 접근 불가 | CDN 배포, 다중 인스턴스 |
