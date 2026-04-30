# 테이블오더 서비스 - 요구사항 명확화 질문

제공해주신 요구사항 문서를 분석했습니다. 아래 질문에 답변해 주시면 보다 정확한 설계와 구현이 가능합니다.
각 질문의 `[Answer]:` 태그 뒤에 선택지 알파벳을 입력해 주세요.

---

## Question 1
백엔드 기술 스택으로 어떤 것을 선호하시나요?

A) Node.js + Express (JavaScript/TypeScript)
B) Spring Boot (Java/Kotlin)
C) Django/FastAPI (Python)
D) NestJS (TypeScript, 구조화된 Node.js 프레임워크)
X) Other (please describe after [Answer]: tag below)

[Answer]: B

---

## Question 2
프론트엔드 기술 스택으로 어떤 것을 선호하시나요?

A) React (JavaScript/TypeScript)
B) Vue.js
C) Next.js (React 기반 풀스택 프레임워크)
D) Angular
X) Other (please describe after [Answer]: tag below)

[Answer]: A

---

## Question 3
데이터베이스로 어떤 것을 사용하시겠습니까?

A) PostgreSQL (관계형 데이터베이스)
B) MySQL (관계형 데이터베이스)
C) MongoDB (NoSQL 문서형 데이터베이스)
D) SQLite (경량 관계형 데이터베이스, 개발/소규모 매장용)
X) Other (please describe after [Answer]: tag below)

[Answer]: B

---

## Question 4
배포 환경은 어떻게 계획하고 계신가요?

A) AWS (EC2, RDS, S3 등)
B) 로컬/온프레미스 서버
C) Docker 컨테이너 기반 (Docker Compose)
D) 배포 환경은 아직 미정, 로컬 개발 환경 우선
X) Other (please describe after [Answer]: tag below)

[Answer]: A

---

## Question 5
고객용 인터페이스와 관리자용 인터페이스를 어떻게 구성하시겠습니까?

A) 하나의 프론트엔드 앱에서 라우팅으로 분리 (모노리스 프론트엔드)
B) 고객용과 관리자용을 별도의 프론트엔드 앱으로 분리
C) 고객용은 모바일 웹 최적화, 관리자용은 데스크톱 웹 최적화 (별도 앱)
X) Other (please describe after [Answer]: tag below)

[Answer]: C

---

## Question 6
매장(Store)은 단일 매장만 지원하면 되나요, 아니면 다중 매장(멀티테넌트)을 지원해야 하나요?

A) 단일 매장만 지원 (MVP 단계)
B) 다중 매장 지원 (하나의 시스템에서 여러 매장 관리)
X) Other (please describe after [Answer]: tag below)

[Answer]: B

---

## Question 7
메뉴 이미지 관리는 어떻게 하시겠습니까? (요구사항에 이미지 URL로 명시되어 있습니다)

A) 외부 이미지 URL만 지원 (직접 URL 입력)
B) 이미지 파일 업로드 기능 포함 (서버에 저장)
C) 이미지 없이 텍스트 메뉴만 MVP에서 지원, 이미지는 추후 추가
X) Other (please describe after [Answer]: tag below)

[Answer]: B

---

## Question 8
동시 접속 사용자 규모는 어느 정도를 예상하시나요?

A) 소규모 (1개 매장, 테이블 10개 이하, 관리자 1~2명)
B) 중규모 (1~5개 매장, 테이블 50개 이하, 관리자 5명 이하)
C) 대규모 (5개 이상 매장, 테이블 100개 이상)
X) Other (please describe after [Answer]: tag below)

[Answer]: C

---

## Question 9
프로젝트 아키텍처 패턴은 어떤 것을 선호하시나요?

A) 모놀리식 (하나의 백엔드 서버에 모든 기능 포함)
B) 마이크로서비스 (주문, 메뉴, 인증 등 서비스 분리)
C) 모듈러 모놀리스 (하나의 서버이지만 모듈별로 명확히 분리)
X) Other (please describe after [Answer]: tag below)

[Answer]: B

---

## Question 10
테스트 전략은 어떻게 하시겠습니까?

A) 단위 테스트 + 통합 테스트 모두 포함
B) 단위 테스트만 우선 구현
C) 테스트는 최소한으로, 핵심 비즈니스 로직만 테스트
X) Other (please describe after [Answer]: tag below)

[Answer]: A

---

## Question 11: Security Extensions
이 프로젝트에 보안 확장 규칙(SECURITY rules)을 적용해야 하나요?

A) Yes — 모든 SECURITY 규칙을 blocking constraint로 적용 (프로덕션 수준 애플리케이션에 권장)
B) No — 모든 SECURITY 규칙 건너뛰기 (PoC, 프로토타입, 실험적 프로젝트에 적합)
X) Other (please describe after [Answer]: tag below)

[Answer]: A

---
