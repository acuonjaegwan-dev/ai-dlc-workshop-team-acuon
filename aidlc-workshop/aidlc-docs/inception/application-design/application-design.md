# 테이블오더 서비스 - Application Design 통합 문서

---

## 1. 아키텍처 개요

### 시스템 구성
- **아키텍처**: 마이크로서비스 (5개 백엔드 서비스 + 2개 프론트엔드 앱)
- **백엔드**: Spring Boot (Java/Kotlin), Spring Cloud Gateway
- **프론트엔드**: React (TypeScript) - 고객용(모바일 웹) / 관리자용(데스크톱 웹)
- **데이터베이스**: MySQL (서비스별 스키마 분리)
- **실시간 통신**: SSE (Server-Sent Events)
- **이미지 저장**: AWS S3
- **배포**: AWS

### 전체 아키텍처 다이어그램

```
+------------------+     +------------------+
|  Customer App    |     |   Admin App      |
|  (React Mobile)  |     |  (React Desktop) |
+--------+---------+     +--------+---------+
         |                        |
         +----------+-------------+
                    |
             +------+------+
             | API Gateway  |
             | Rate Limit   |
             | JWT Filter   |
             | CORS/Headers |
             +------+------+
                    |
     +---------+----+----+---------+---------+
     |         |         |         |         |
+----+---+ +---+----+ +-+------+ ++-------+ ++----------+
|  Auth  | | Store  | |  Menu  | | Order  | |Notification|
|Service | |Service | |Service | |Service | |  Service   |
+----+---+ +---+----+ +---+----+ +---+----+ +-----+-----+
     |         |           |         |             |
+----+---------+-----------+---------+-------------+--+
|                    MySQL (RDS)                      |
| auth_db | store_db | menu_db | order_db | notif_db  |
+-------------------+--------------------------------+
                    |
              +-----+-----+
              |   AWS S3   |
              | (이미지)    |
              +-----------+
```

---

## 2. 서비스 구성 요약

| 서비스 | 역할 | 소유 데이터 | 주요 API |
|---|---|---|---|
| **API Gateway** | 라우팅, 인증 필터, 보안 | - | 프록시 라우팅 |
| **Auth Service** | 인증/인가 (RBAC: OWNER/STAFF) | admin_users, login_attempts | 로그인, 토큰 발급/검증 |
| **Store Service** | 매장/테이블 관리 | stores, tables, table_sessions | 테이블 CRUD, 세션 관리 |
| **Menu Service** | 메뉴 관리 | categories, menus | 메뉴 CRUD, 이미지 업로드 |
| **Order Service** | 주문 처리/실시간 알림 | orders, order_items, order_history | 주문 CRUD, 수량 변경, SSE 스트림 |
| **Notification Service** | 알림 관리 | notification_history | 주문 변경 이메일 전송 |

---

## 3. 서비스 간 통신

### 동기 통신 (REST)
| 호출자 | 대상 | 목적 | 시점 |
|---|---|---|---|
| API Gateway | Auth Service | JWT 토큰 검증 | 모든 인증 요청 |
| Order Service | Store Service | 세션 확인/시작 | 주문 생성 시 |
| Store Service | Order Service | 주문 아카이빙 | 이용 완료 시 |
| Order Service | Notification Service | 이메일 알림 요청 | 주문 수량 변경 시 |

### 비동기 통신 (SSE)
| 발행자 | 구독자 | 이벤트 | 지연 |
|---|---|---|---|
| Order Service | Admin App | 신규 주문, 상태 변경, 삭제 | 2초 이내 |

---

## 4. 보안 설계 (SECURITY Rules 적용)

| 규칙 | 적용 위치 | 구현 방식 |
|---|---|---|
| SECURITY-01 | RDS, S3 | 암호화 at rest/in transit, TLS 1.2+ |
| SECURITY-02 | API Gateway | 접근 로깅 활성화 |
| SECURITY-03 | 모든 서비스 | 구조화된 로깅 (SLF4J + Logback) |
| SECURITY-04 | API Gateway | HTTP 보안 헤더 설정 |
| SECURITY-05 | 모든 서비스 | Bean Validation, Parameterized Query |
| SECURITY-06 | AWS IAM | 최소 권한 정책 |
| SECURITY-07 | VPC, SG | deny-by-default 네트워크 |
| SECURITY-08 | API Gateway, 각 서비스 | JWT 검증, RBAC, CORS 제한 |
| SECURITY-09 | 모든 서비스 | 기본 자격증명 제거, 에러 마스킹 |
| SECURITY-10 | 빌드 시스템 | 의존성 고정, 취약점 스캔 |
| SECURITY-11 | 설계 전반 | 관심사 분리, Rate Limiting, 오용 시나리오 |
| SECURITY-12 | Auth Service | bcrypt, 세션 관리, brute-force 방지 |
| SECURITY-13 | CI/CD, CDN | SRI, 파이프라인 보안 |
| SECURITY-14 | CloudWatch | 보안 이벤트 알림, 로그 보존 90일+ |
| SECURITY-15 | 모든 서비스 | 글로벌 에러 핸들러, fail-closed |

---

## 5. 프론트엔드 구성

| 앱 | 대상 | 최적화 | 주요 화면 | 상태 관리 |
|---|---|---|---|---|
| Customer App | 고객 태블릿 | 모바일 웹 | 메뉴, 장바구니, 주문, 주문내역 | 장바구니: localStorage |
| Admin App | 매장 운영자 | 데스크톱 웹 | 로그인, 대시보드, 테이블관리, 메뉴관리 | SSE 실시간 상태 |

---

## 상세 문서 참조
- 컴포넌트 정의: `components.md`
- 메서드 시그니처: `component-methods.md`
- 서비스 오케스트레이션: `services.md`
- 의존관계: `component-dependency.md`
