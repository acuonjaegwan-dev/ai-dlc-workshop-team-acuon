# 테이블오더 서비스 - Unit of Work ↔ Story 매핑

---

## Unit → Story 매핑

### Unit 1: 기반 서비스 (Auth + Store + API Gateway)
| Story ID | Story 제목 | 관련 서비스 | 관련 기능 |
|---|---|---|---|
| US-A01 | 매장 관리자 로그인 | Auth | 관리자 인증, JWT 발급, RBAC |
| US-C01 | 테이블 태블릿 자동 접근 | Auth, Store | 테이블 인증, 테이블 정보 |
| US-A03 | 테이블 관리 및 세션 처리 | Store | 테이블 CRUD, 세션 시작/종료 |

### Unit 2: 메뉴 서비스 (Menu)
| Story ID | Story 제목 | 관련 서비스 | 관련 기능 |
|---|---|---|---|
| US-A04 | 메뉴 관리 | Menu | 메뉴 CRUD, 이미지 업로드 |
| US-C02 | 메뉴 조회 및 탐색 | Menu | 메뉴 목록/상세 조회 API |

### Unit 3: 주문 서비스 (Order + Notification)
| Story ID | Story 제목 | 관련 서비스 | 관련 기능 |
|---|---|---|---|
| US-C04 | 주문 생성 및 확정 | Order | 주문 생성, 세션 자동 시작 |
| US-C05 | 주문 내역 조회 | Order | 현재 세션 주문 조회 |
| US-A02 | 실시간 주문 모니터링 | Order | SSE 스트림, 주문 상태 변경 |
| US-A03 | 테이블 관리 및 세션 처리 | Order, Notification | 주문 삭제, 수량 변경, 아카이빙, 이메일 알림 |

### Unit 4: 프론트엔드 (Customer App + Admin App)
| Story ID | Story 제목 | 관련 앱 | 관련 기능 |
|---|---|---|---|
| US-C01 | 테이블 태블릿 자동 접근 | Customer | 자동 로그인 UI |
| US-C02 | 메뉴 조회 및 탐색 | Customer | 메뉴 화면, 카드 레이아웃 |
| US-C03 | 장바구니 관리 | Customer | 장바구니 UI, localStorage |
| US-C04 | 주문 생성 및 확정 | Customer | 주문 확인/확정 UI |
| US-C05 | 주문 내역 조회 | Customer | 주문 내역 화면 |
| US-A01 | 매장 관리자 로그인 | Admin | 로그인 UI, 역할 표시 |
| US-A02 | 실시간 주문 모니터링 | Admin | 대시보드, SSE 연결 |
| US-A03 | 테이블 관리 및 세션 처리 | Admin | 테이블 관리 UI |
| US-A04 | 메뉴 관리 | Admin | 메뉴 관리 UI |

---

## Story → Unit 매핑 (역방향)

| Story ID | Story 제목 | 관련 Units |
|---|---|---|
| US-C01 | 테이블 태블릿 자동 접근 | Unit 1, Unit 4 |
| US-C02 | 메뉴 조회 및 탐색 | Unit 2, Unit 4 |
| US-C03 | 장바구니 관리 | Unit 4 (클라이언트 전용) |
| US-C04 | 주문 생성 및 확정 | Unit 3, Unit 4 |
| US-C05 | 주문 내역 조회 | Unit 3, Unit 4 |
| US-A01 | 매장 관리자 로그인 | Unit 1, Unit 4 |
| US-A02 | 실시간 주문 모니터링 | Unit 3, Unit 4 |
| US-A03 | 테이블 관리 및 세션 처리 | Unit 1, Unit 3, Unit 4 |
| US-A04 | 메뉴 관리 | Unit 2, Unit 4 |

---

## 커버리지 검증

✅ 모든 User Story(US-C01~C05, US-A01~A04)가 최소 1개 이상의 Unit에 매핑됨
✅ 모든 Unit(1~4)이 최소 1개 이상의 Story에 매핑됨
