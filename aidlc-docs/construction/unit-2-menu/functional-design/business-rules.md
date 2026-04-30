# Unit 2: 메뉴 서비스 - 비즈니스 규칙

---

## BR-MENU-01: 메뉴 등록
- 메뉴명, 가격, 카테고리는 필수
- 가격: 0 이상 정수
- 카테고리는 동일 매장 내 존재하는 카테고리여야 함
- 이미지는 선택사항 (별도 업로드 API)

## BR-MENU-02: 메뉴 수정
- OWNER만 수정 가능
- 가격 변경 시 기존 주문에는 영향 없음 (주문 시점 가격 저장)

## BR-MENU-03: 메뉴 삭제
- OWNER만 삭제 가능
- 소프트 삭제 (isActive = false)

## BR-MENU-04: 이미지 업로드
- 허용 형식: JPEG, PNG, WebP
- 최대 크기: 5MB
- S3에 저장, URL 반환
- 경로: `stores/{storeId}/menus/{menuId}/{filename}`

## BR-MENU-05: 메뉴 노출 순서
- sortOrder 필드로 정렬
- 동일 sortOrder 시 생성일 순

## BR-MENU-06: 카테고리 관리
- 카테고리명은 매장 내 고유
- 카테고리 삭제 시 해당 카테고리의 메뉴가 있으면 삭제 불가
