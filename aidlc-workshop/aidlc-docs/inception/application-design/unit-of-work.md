# 테이블오더 서비스 - Unit of Work 정의

## 분해 전략
- **아키텍처**: 마이크로서비스 (6개 백엔드 서비스 + 2개 프론트엔드 앱)
- **Unit of Work**: 관련 서비스를 논리적으로 묶어 4개 Unit으로 구성
- **구현 순서**: 의존관계 기반 (기반 서비스 → 비즈니스 서비스 → 프론트엔드)

> **Note**: 마이크로서비스 컴포넌트(Auth, Store, Menu, Order, Notification, API Gateway)는 그대로 유지됩니다. Unit of Work는 구현 작업 단위를 묶은 것입니다.

---

## Unit 정의

### Unit 1: 기반 서비스 (Auth + Store + API Gateway)
| 항목 | 내용 |
|---|---|
| **포함 서비스** | Auth Service, Store Service, API Gateway |
| **기술** | Spring Boot, Spring Security, Spring Cloud Gateway, JWT |
| **책임** | 관리자 인증(OWNER/STAFF), 테이블 인증, 매장/테이블 CRUD, 세션 관리, 라우팅, 보안 필터 |
| **데이터** | admin_users, login_attempts (auth_db) / stores, tables, table_sessions (store_db) |
| **구현 우선순위** | 1순위 (모든 서비스의 인증/매장/라우팅 기반) |
| **예상 복잡도** | High |

**이 Unit에서 구현하는 것:**
- Auth Service: 관리자 로그인/로그아웃, JWT 발급/검증, RBAC (OWNER/STAFF), 테이블 인증, brute-force 방지
- Store Service: 매장 정보 관리, 테이블 CRUD, 테이블 세션 시작/종료, 이용 완료 처리
- API Gateway: 라우팅 설정, JWT 인증 필터, Rate Limiting, CORS, 보안 헤더, 접근 로깅

---

### Unit 2: 메뉴 서비스 (Menu)
| 항목 | 내용 |
|---|---|
| **포함 서비스** | Menu Service |
| **기술** | Spring Boot, JPA/Hibernate, AWS S3 SDK |
| **책임** | 메뉴 CRUD, 카테고리 관리, 이미지 업로드(S3), 노출 순서 관리 |
| **데이터** | categories, menus (menu_db) |
| **구현 우선순위** | 2순위 (Unit 1 완료 후, Unit 3과 병렬 가능) |
| **예상 복잡도** | Medium |

**이 Unit에서 구현하는 것:**
- Menu Service: 메뉴 등록/조회/수정/삭제, 카테고리 CRUD, 이미지 파일 업로드(S3), 메뉴 노출 순서 조정, 입력 검증

---

### Unit 3: 주문 서비스 (Order + Notification)
| 항목 | 내용 |
|---|---|
| **포함 서비스** | Order Service, Notification Service |
| **기술** | Spring Boot, JPA/Hibernate, SSE (SseEmitter), AWS SES/JavaMailSender |
| **책임** | 주문 CRUD, 수량 변경(RBAC), 상태 관리, SSE 실시간 알림, 주문 이력 아카이빙, 이메일 알림 |
| **데이터** | orders, order_items, order_history (order_db) / notification_history (notification_db) |
| **구현 우선순위** | 2순위 (Unit 1 완료 후, Unit 2와 병렬 가능) |
| **예상 복잡도** | High (SSE, 세션 연동, 권한 검증, 이메일 전송) |

**이 Unit에서 구현하는 것:**
- Order Service: 주문 생성, 주문 조회(세션별/전체), 주문 상태 변경, 주문 삭제, 수량 변경(하향 OWNER만), SSE 실시간 스트림, 주문 아카이빙, 과거 이력 조회
- Notification Service: 주문 변경 이메일 전송, 이메일 템플릿, 알림 이력 저장

---

### Unit 4: 프론트엔드 (Customer App + Admin App)
| 항목 | 내용 |
|---|---|
| **포함 앱** | Customer App (모바일 웹), Admin App (데스크톱 웹) |
| **기술** | React (TypeScript) |
| **책임** | 고객 주문 UI, 관리자 운영 UI |
| **구현 우선순위** | 3순위 (백엔드 API 완료 후) |
| **예상 복잡도** | High (SSE 실시간, 대시보드, RBAC UI, 모바일/데스크톱 최적화) |

**이 Unit에서 구현하는 것:**
- Customer App: 자동 로그인, 메뉴 탐색(카드 레이아웃), 장바구니(localStorage), 주문 생성/확정, 주문 내역 조회
- Admin App: 관리자 로그인(역할 표시), 주문 모니터링 대시보드(SSE), 주문 상태 변경, 테이블 관리(설정/이용완료/주문삭제/수량변경), 메뉴 관리(CRUD/이미지), 과거 내역 조회

---

## 구현 순서 (권장)

```
Phase 1: Unit 1 - 기반 서비스 (Auth + Store + Gateway)
    |
Phase 2: Unit 2 + Unit 3 (병렬)
    |    Unit 2 - 메뉴 서비스
    |    Unit 3 - 주문 서비스 + 알림
    |
Phase 3: Unit 4 - 프론트엔드 (Customer + Admin)
```

---

## 코드 조직 구조 (Greenfield)

```
table-order/
+-- auth-service/           # Unit 1
+-- store-service/          # Unit 1
+-- api-gateway/            # Unit 1
+-- menu-service/           # Unit 2
+-- order-service/          # Unit 3
+-- notification-service/   # Unit 3
+-- customer-app/           # Unit 4
+-- admin-app/              # Unit 4
+-- settings.gradle         # Gradle multi-project
+-- build.gradle            # Root build
```
