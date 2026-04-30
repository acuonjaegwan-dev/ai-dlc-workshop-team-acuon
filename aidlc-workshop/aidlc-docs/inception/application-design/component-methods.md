# 테이블오더 서비스 - 컴포넌트 메서드 정의

> **Note**: 상세 비즈니스 규칙은 Functional Design (CONSTRUCTION) 단계에서 정의됩니다.
> 여기서는 메서드 시그니처와 고수준 목적만 정의합니다.

---

## 1. Auth Service

### AuthController
| 메서드 | HTTP | 경로 | 입력 | 출력 | 목적 |
|---|---|---|---|---|---|
| `adminLogin` | POST | `/api/auth/admin/login` | `{storeId, username, password}` | `{token, expiresIn}` | 관리자 로그인, JWT 발급 |
| `adminLogout` | POST | `/api/auth/admin/logout` | JWT Header | `{success}` | 관리자 로그아웃, 토큰 무효화 |
| `tableLogin` | POST | `/api/auth/table/login` | `{storeId, tableNumber, password}` | `{token, tableSession}` | 테이블 태블릿 인증 |
| `refreshToken` | POST | `/api/auth/refresh` | `{refreshToken}` | `{token, expiresIn}` | 토큰 갱신 |
| `validateToken` | GET | `/api/auth/validate` | JWT Header | `{valid, claims}` | 토큰 유효성 검증 (Gateway용) |

### AuthService
| 메서드 | 입력 | 출력 | 목적 |
|---|---|---|---|
| `authenticateAdmin` | `storeId, username, password` | `AdminAuthResult` | 관리자 인증 처리 |
| `authenticateTable` | `storeId, tableNumber, password` | `TableAuthResult` | 테이블 인증 처리 |
| `generateToken` | `claims` | `JwtToken` | JWT 토큰 생성 |
| `invalidateToken` | `token` | `void` | 토큰 무효화 |
| `checkLoginAttempts` | `storeId, username` | `boolean` | 로그인 시도 횟수 확인 |

---

## 2. Store Service

### StoreController
| 메서드 | HTTP | 경로 | 입력 | 출력 | 목적 |
|---|---|---|---|---|---|
| `getStore` | GET | `/api/stores/{storeId}` | storeId | `StoreDto` | 매장 정보 조회 |

### TableController
| 메서드 | HTTP | 경로 | 입력 | 출력 | 목적 |
|---|---|---|---|---|---|
| `getTables` | GET | `/api/stores/{storeId}/tables` | storeId | `List<TableDto>` | 매장 테이블 목록 조회 |
| `createTable` | POST | `/api/stores/{storeId}/tables` | `{tableNumber, password}` | `TableDto` | 테이블 등록 (초기 설정) |
| `updateTable` | PUT | `/api/stores/{storeId}/tables/{tableId}` | `{tableNumber, password}` | `TableDto` | 테이블 정보 수정 |
| `deleteTable` | DELETE | `/api/stores/{storeId}/tables/{tableId}` | tableId | `void` | 테이블 삭제 |

### TableSessionController
| 메서드 | HTTP | 경로 | 입력 | 출력 | 목적 |
|---|---|---|---|---|---|
| `getActiveSession` | GET | `/api/stores/{storeId}/tables/{tableId}/session` | tableId | `SessionDto` | 현재 활성 세션 조회 |
| `completeSession` | POST | `/api/stores/{storeId}/tables/{tableId}/session/complete` | tableId | `SessionDto` | 테이블 이용 완료 (세션 종료) |

### StoreService / TableService / TableSessionService
| 메서드 | 목적 |
|---|---|
| `getStoreById` | 매장 정보 조회 |
| `getTablesByStoreId` | 매장 테이블 목록 조회 |
| `createTable` | 테이블 등록 및 세션 생성 |
| `completeTableSession` | 세션 종료, Order Service에 이력 아카이빙 요청 |
| `startNewSession` | 새 세션 시작 (첫 주문 시 자동) |

---

## 3. Menu Service

### MenuController
| 메서드 | HTTP | 경로 | 입력 | 출력 | 목적 |
|---|---|---|---|---|---|
| `getMenusByStore` | GET | `/api/stores/{storeId}/menus` | storeId, categoryId(opt) | `List<MenuDto>` | 메뉴 목록 조회 (카테고리 필터) |
| `getMenuDetail` | GET | `/api/stores/{storeId}/menus/{menuId}` | menuId | `MenuDto` | 메뉴 상세 조회 |
| `createMenu` | POST | `/api/stores/{storeId}/menus` | `MenuCreateRequest` | `MenuDto` | 메뉴 등록 |
| `updateMenu` | PUT | `/api/stores/{storeId}/menus/{menuId}` | `MenuUpdateRequest` | `MenuDto` | 메뉴 수정 |
| `deleteMenu` | DELETE | `/api/stores/{storeId}/menus/{menuId}` | menuId | `void` | 메뉴 삭제 |
| `updateMenuOrder` | PUT | `/api/stores/{storeId}/menus/order` | `List<{menuId, sortOrder}>` | `void` | 메뉴 노출 순서 변경 |
| `uploadMenuImage` | POST | `/api/stores/{storeId}/menus/{menuId}/image` | MultipartFile | `{imageUrl}` | 메뉴 이미지 업로드 |

### CategoryController
| 메서드 | HTTP | 경로 | 입력 | 출력 | 목적 |
|---|---|---|---|---|---|
| `getCategories` | GET | `/api/stores/{storeId}/categories` | storeId | `List<CategoryDto>` | 카테고리 목록 조회 |
| `createCategory` | POST | `/api/stores/{storeId}/categories` | `{name, sortOrder}` | `CategoryDto` | 카테고리 등록 |
| `updateCategory` | PUT | `/api/stores/{storeId}/categories/{categoryId}` | `{name, sortOrder}` | `CategoryDto` | 카테고리 수정 |
| `deleteCategory` | DELETE | `/api/stores/{storeId}/categories/{categoryId}` | categoryId | `void` | 카테고리 삭제 |

### MenuService / CategoryService / ImageService
| 메서드 | 목적 |
|---|---|
| `getMenusByStoreAndCategory` | 카테고리별 메뉴 조회 |
| `createMenu` | 메뉴 등록 (입력 검증 포함) |
| `updateMenu` | 메뉴 수정 |
| `deleteMenu` | 메뉴 삭제 |
| `uploadImage` | S3에 이미지 업로드, URL 반환 |
| `validateMenuInput` | 필수 필드, 가격 범위 검증 |

---

## 4. Order Service

### OrderController
| 메서드 | HTTP | 경로 | 입력 | 출력 | 목적 |
|---|---|---|---|---|---|
| `createOrder` | POST | `/api/stores/{storeId}/orders` | `OrderCreateRequest` | `OrderDto` | 주문 생성 |
| `getOrdersBySession` | GET | `/api/stores/{storeId}/tables/{tableId}/orders` | tableId, sessionId | `List<OrderDto>` | 현재 세션 주문 조회 |
| `getOrdersByTable` | GET | `/api/stores/{storeId}/tables/{tableId}/orders/all` | tableId | `List<OrderDto>` | 테이블 전체 주문 조회 (관리자) |
| `updateOrderStatus` | PUT | `/api/stores/{storeId}/orders/{orderId}/status` | `{status}` | `OrderDto` | 주문 상태 변경 |
| `deleteOrder` | DELETE | `/api/stores/{storeId}/orders/{orderId}` | orderId | `void` | 주문 삭제 (관리자) |
| `updateOrderItemQuantity` | PUT | `/api/stores/{storeId}/orders/{orderId}/items/{itemId}/quantity` | `{quantity}` | `OrderDto` | 주문 항목 수량 변경 (하향: OWNER만) |
| `getOrderHistory` | GET | `/api/stores/{storeId}/tables/{tableId}/orders/history` | tableId, dateFrom, dateTo | `List<OrderHistoryDto>` | 과거 주문 이력 조회 |
| `archiveSessionOrders` | POST | `/api/stores/{storeId}/tables/{tableId}/orders/archive` | tableId, sessionId | `void` | 세션 주문 아카이빙 |

### OrderSseController
| 메서드 | HTTP | 경로 | 입력 | 출력 | 목적 |
|---|---|---|---|---|---|
| `subscribeOrders` | GET | `/api/stores/{storeId}/orders/stream` | storeId | `SseEmitter` | SSE 주문 실시간 스트림 구독 |

### OrderService / OrderHistoryService / OrderSseService
| 메서드 | 목적 |
|---|---|
| `createOrder` | 주문 생성, 세션 자동 시작, SSE 이벤트 발행 |
| `getOrdersBySession` | 현재 세션 주문 조회 |
| `updateOrderStatus` | 주문 상태 변경, SSE 이벤트 발행 |
| `deleteOrder` | 주문 삭제, 총 주문액 재계산, SSE 이벤트 발행 |
| `updateOrderItemQuantity` | 주문 항목 수량 변경, 권한 검증(하향은 OWNER만), 총 주문액 재계산, SSE 이벤트 발행, Notification Service에 이메일 요청 |
| `archiveSessionOrders` | 세션 주문을 OrderHistory로 이동 |
| `getOrderHistory` | 과거 주문 이력 조회 (날짜 필터) |
| `publishOrderEvent` | SSE 이벤트 발행 (신규 주문, 상태 변경, 삭제) |

---

## 5. Notification Service

### NotificationController
| 메서드 | HTTP | 경로 | 입력 | 출력 | 목적 |
|---|---|---|---|---|---|
| `sendOrderChangeEmail` | POST | `/internal/notifications/order-change` | `{storeId, orderId, changeType, changedBy, details}` | `{success}` | 주문 변경 이메일 전송 |

### NotificationService / EmailService
| 메서드 | 목적 |
|---|---|
| `sendOrderChangeNotification` | 주문 변경 알림 처리 (OWNER 이메일 조회 후 전송) |
| `sendEmail` | 이메일 발송 (AWS SES 또는 SMTP) |
| `buildOrderChangeEmailTemplate` | 주문 변경 이메일 템플릿 생성 |
| `logNotification` | 알림 발송 이력 저장 |

---

## 6. API Gateway

### Gateway Filters
| 필터 | 목적 |
|---|---|
| `JwtAuthenticationFilter` | JWT 토큰 검증, 인증 필터 |
| `RateLimitingFilter` | Rate Limiting (IP/사용자 기반) |
| `CorsFilter` | CORS 정책 적용 |
| `SecurityHeaderFilter` | HTTP 보안 헤더 설정 |
| `AccessLoggingFilter` | 요청/응답 접근 로깅 |
| `RequestRoutingConfig` | 서비스별 라우팅 설정 |
