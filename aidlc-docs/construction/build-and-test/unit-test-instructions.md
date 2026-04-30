# Unit Test Execution - 테이블오더 서비스

## 백엔드 단위 테스트

### 전체 실행
```bash
./gradlew test
```

### 서비스별 실행
```bash
./gradlew :auth-service:test
./gradlew :store-service:test
./gradlew :menu-service:test
./gradlew :order-service:test
```

### 테스트 목록

#### Auth Service (auth-service)
| 테스트 클래스 | 테스트 케이스 | 검증 내용 |
|---|---|---|
| AuthServiceTest | authenticateAdmin_success | 관리자 로그인 성공 시 JWT 반환 |
| AuthServiceTest | authenticateAdmin_wrongPassword | 잘못된 비밀번호 시 예외 |
| AuthServiceTest | authenticateAdmin_accountLocked | 계정 잠금 시 예외 |
| TokenServiceTest | generateAndValidateAdminToken | 관리자 토큰 생성/검증 |
| TokenServiceTest | generateAndValidateTableToken | 테이블 토큰 생성/검증 |
| TokenServiceTest | isTokenValid_invalidToken | 유효하지 않은 토큰 false |
| TokenServiceTest | isTokenValid_validToken | 유효한 토큰 true |

#### Store Service (store-service)
| 테스트 클래스 | 테스트 케이스 | 검증 내용 |
|---|---|---|
| TableSessionServiceTest | startSession_createsNewSession | 새 세션 생성 |
| TableSessionServiceTest | completeSession_success | 이용 완료 성공 |
| TableSessionServiceTest | completeSession_noActiveSession | 활성 세션 없을 때 예외 |
| TableSessionServiceTest | completeSession_archiveFails_rollback | 아카이빙 실패 시 롤백 |

#### Menu Service (menu-service)
| 테스트 클래스 | 테스트 케이스 | 검증 내용 |
|---|---|---|
| MenuServiceTest | createMenu_success | 메뉴 생성 성공 |
| MenuServiceTest | createMenu_categoryNotFound | 카테고리 미존재 시 예외 |
| MenuServiceTest | deleteMenu_softDelete | 소프트 삭제 확인 |

#### Order Service (order-service)
| 테스트 클래스 | 테스트 케이스 | 검증 내용 |
|---|---|---|
| OrderServiceTest | createOrder_success | 주문 생성 및 SSE 이벤트 발행 |
| OrderServiceTest | updateOrderItemQuantity_staffDecreaseThrows | STAFF 수량 하향 차단 |
| OrderServiceTest | updateOrderItemQuantity_ownerDecreaseSuccess | OWNER 수량 하향 성공 + 알림 |

### 테스트 리포트
```bash
# HTML 리포트 위치
# auth-service/build/reports/tests/test/index.html
# store-service/build/reports/tests/test/index.html
# menu-service/build/reports/tests/test/index.html
# order-service/build/reports/tests/test/index.html
```

## 프론트엔드 단위 테스트

```bash
cd customer-app && npm test
cd admin-app && npm test
```

## 예상 결과
- **백엔드**: 14개 테스트 전체 통과
- **프론트엔드**: 추후 테스트 추가 예정
- **커버리지 목표**: 80% 이상 (핵심 비즈니스 로직)
