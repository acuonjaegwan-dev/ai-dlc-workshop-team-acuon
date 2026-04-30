# Unit 1: 기반 서비스 - 도메인 엔티티

---

## Auth Service 엔티티

### AdminUser (관리자 계정)
| 필드 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | Long | PK, Auto Increment | 관리자 ID |
| storeId | Long | FK(stores), NOT NULL | 소속 매장 ID |
| username | String(50) | NOT NULL, UNIQUE(storeId+username) | 사용자명 |
| password | String(255) | NOT NULL | bcrypt 해싱된 비밀번호 |
| role | Enum(OWNER, STAFF) | NOT NULL | 역할 |
| email | String(100) | NULL 허용 | 이메일 (OWNER는 필수, 주문 변경 알림용) |
| isActive | Boolean | NOT NULL, DEFAULT true | 활성 상태 |
| createdAt | DateTime | NOT NULL | 생성 시각 |
| updatedAt | DateTime | NOT NULL | 수정 시각 |

### LoginAttempt (로그인 시도 기록)
| 필드 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | Long | PK, Auto Increment | 기록 ID |
| storeId | Long | NOT NULL | 매장 ID |
| username | String(50) | NOT NULL | 시도한 사용자명 |
| attemptedAt | DateTime | NOT NULL | 시도 시각 |
| success | Boolean | NOT NULL | 성공 여부 |
| ipAddress | String(45) | NULL | 접속 IP |

### TableCredential (테이블 인증 정보)
| 필드 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | Long | PK, Auto Increment | 인증 정보 ID |
| storeId | Long | FK(stores), NOT NULL | 매장 ID |
| tableId | Long | FK(tables), NOT NULL, UNIQUE | 테이블 ID |
| password | String(255) | NOT NULL | bcrypt 해싱된 비밀번호 |
| createdAt | DateTime | NOT NULL | 생성 시각 |

---

## Store Service 엔티티

### Store (매장)
| 필드 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | Long | PK, Auto Increment | 매장 ID |
| name | String(100) | NOT NULL | 매장명 |
| businessNumber | String(20) | UNIQUE | 사업자 번호 |
| address | String(255) | NULL | 매장 주소 |
| phone | String(20) | NULL | 매장 전화번호 |
| isActive | Boolean | NOT NULL, DEFAULT true | 활성 상태 |
| createdAt | DateTime | NOT NULL | 생성 시각 |
| updatedAt | DateTime | NOT NULL | 수정 시각 |

### StoreTable (테이블)
| 필드 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | Long | PK, Auto Increment | 테이블 ID |
| storeId | Long | FK(stores), NOT NULL | 매장 ID |
| tableNumber | Integer | NOT NULL, UNIQUE(storeId+tableNumber) | 테이블 번호 |
| isActive | Boolean | NOT NULL, DEFAULT true | 활성 상태 |
| createdAt | DateTime | NOT NULL | 생성 시각 |
| updatedAt | DateTime | NOT NULL | 수정 시각 |

### TableSession (테이블 세션)
| 필드 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | Long | PK, Auto Increment | 세션 ID |
| storeId | Long | FK(stores), NOT NULL | 매장 ID |
| tableId | Long | FK(tables), NOT NULL | 테이블 ID |
| sessionToken | String(36) | NOT NULL, UNIQUE | 세션 토큰 (UUID) |
| status | Enum(ACTIVE, COMPLETED) | NOT NULL | 세션 상태 |
| startedAt | DateTime | NOT NULL | 세션 시작 시각 (첫 주문 시) |
| completedAt | DateTime | NULL | 세션 종료 시각 (이용 완료 시) |
| createdAt | DateTime | NOT NULL | 생성 시각 |

---

## 엔티티 관계도

```
Store (1) ──── (N) AdminUser
Store (1) ──── (N) StoreTable
Store (1) ──── (N) TableCredential
StoreTable (1) ──── (N) TableSession
StoreTable (1) ──── (1) TableCredential
```
