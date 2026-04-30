# Unit 2: 메뉴 서비스 - 도메인 엔티티

---

## Menu Service 엔티티

### Category (카테고리)
| 필드 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | Long | PK, Auto Increment | 카테고리 ID |
| storeId | Long | NOT NULL | 매장 ID |
| name | String(50) | NOT NULL, UNIQUE(storeId+name) | 카테고리명 |
| sortOrder | Integer | NOT NULL, DEFAULT 0 | 노출 순서 |
| createdAt | DateTime | NOT NULL | 생성 시각 |
| updatedAt | DateTime | NOT NULL | 수정 시각 |

### Menu (메뉴)
| 필드 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | Long | PK, Auto Increment | 메뉴 ID |
| storeId | Long | NOT NULL | 매장 ID |
| categoryId | Long | FK(categories), NOT NULL | 카테고리 ID |
| name | String(100) | NOT NULL | 메뉴명 |
| price | Integer | NOT NULL, MIN 0 | 가격 (원) |
| description | String(500) | NULL | 메뉴 설명 |
| imageUrl | String(500) | NULL | 이미지 URL (S3) |
| sortOrder | Integer | NOT NULL, DEFAULT 0 | 노출 순서 |
| isActive | Boolean | NOT NULL, DEFAULT true | 활성 상태 |
| createdAt | DateTime | NOT NULL | 생성 시각 |
| updatedAt | DateTime | NOT NULL | 수정 시각 |

### 엔티티 관계도
```
Category (1) ──── (N) Menu
```
