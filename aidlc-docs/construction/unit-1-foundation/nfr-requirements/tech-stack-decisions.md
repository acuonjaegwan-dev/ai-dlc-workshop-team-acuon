# Unit 1: 기반 서비스 - Tech Stack Decisions

---

## 핵심 기술 스택

| 영역 | 기술 | 버전 | 선택 이유 |
|---|---|---|---|
| **언어** | Java | 17 (LTS) | Spring Boot 호환, 장기 지원 |
| **프레임워크** | Spring Boot | 3.2.x | 마이크로서비스 표준, 풍부한 생태계 |
| **API Gateway** | Spring Cloud Gateway | 4.1.x | Spring 생태계 통합, 리액티브 지원 |
| **보안** | Spring Security | 6.2.x | JWT, RBAC, 인증/인가 표준 |
| **JWT** | jjwt (io.jsonwebtoken) | 0.12.x | 경량, 널리 사용됨 |
| **ORM** | Spring Data JPA + Hibernate | 3.2.x / 6.4.x | 표준 JPA, 생산성 |
| **DB** | MySQL | 8.0+ | 요구사항 결정, AWS RDS 호환 |
| **DB 마이그레이션** | Flyway | 10.x | 스키마 버전 관리 |
| **빌드** | Gradle (Kotlin DSL) | 8.x | 멀티 프로젝트 지원, 성능 |
| **테스트** | JUnit 5 + Mockito + Testcontainers | 5.10.x / 5.x / 1.19.x | 단위+통합 테스트 |
| **로깅** | SLF4J + Logback | 2.0.x / 1.4.x | Spring Boot 기본, JSON 출력 |
| **검증** | Jakarta Bean Validation (Hibernate Validator) | 3.0 / 8.0.x | 입력 검증 표준 |
| **비밀번호** | BCryptPasswordEncoder | Spring Security 내장 | bcrypt 해싱 |

---

## 서비스별 추가 의존성

### Auth Service
| 라이브러리 | 용도 |
|---|---|
| spring-boot-starter-web | REST API |
| spring-boot-starter-security | 인증/인가 |
| spring-boot-starter-data-jpa | DB 접근 |
| jjwt-api, jjwt-impl, jjwt-jackson | JWT 생성/검증 |
| mysql-connector-j | MySQL 드라이버 |
| spring-boot-starter-validation | 입력 검증 |
| spring-boot-starter-actuator | 헬스체크, 메트릭 |

### Store Service
| 라이브러리 | 용도 |
|---|---|
| spring-boot-starter-web | REST API |
| spring-boot-starter-data-jpa | DB 접근 |
| mysql-connector-j | MySQL 드라이버 |
| spring-boot-starter-validation | 입력 검증 |
| spring-boot-starter-actuator | 헬스체크, 메트릭 |
| spring-cloud-starter-openfeign | 서비스 간 REST 호출 (Order Service) |

### API Gateway
| 라이브러리 | 용도 |
|---|---|
| spring-cloud-starter-gateway | 리액티브 게이트웨이 |
| jjwt-api, jjwt-impl, jjwt-jackson | JWT 검증 |
| spring-boot-starter-actuator | 헬스체크, 메트릭 |
| spring-cloud-starter-circuitbreaker-resilience4j | Circuit Breaker |
| bucket4j-core | Rate Limiting |

---

## 테스트 전략

| 테스트 유형 | 도구 | 대상 |
|---|---|---|
| **단위 테스트** | JUnit 5 + Mockito | Service, Util 레이어 |
| **통합 테스트** | Spring Boot Test + Testcontainers (MySQL) | Repository, Controller 레이어 |
| **API 테스트** | MockMvc / WebTestClient | REST API 엔드포인트 |
| **보안 테스트** | Spring Security Test | 인증/인가 검증 |

---

## 프로젝트 구조 (서비스별)

```
{service-name}/
+-- src/
|   +-- main/
|   |   +-- java/com/tableorder/{service}/
|   |   |   +-- config/          # 설정 클래스
|   |   |   +-- controller/      # REST Controller
|   |   |   +-- service/         # 비즈니스 로직
|   |   |   +-- repository/      # JPA Repository
|   |   |   +-- domain/          # 엔티티, VO
|   |   |   +-- dto/             # Request/Response DTO
|   |   |   +-- exception/       # 커스텀 예외
|   |   |   +-- security/        # 보안 관련 (Auth만)
|   |   |   +-- filter/          # 필터 (Gateway만)
|   |   +-- resources/
|   |       +-- application.yml
|   |       +-- application-local.yml
|   |       +-- application-prod.yml
|   |       +-- db/migration/    # Flyway 마이그레이션
|   +-- test/
|       +-- java/com/tableorder/{service}/
|           +-- controller/      # Controller 테스트
|           +-- service/         # Service 테스트
|           +-- repository/      # Repository 테스트
+-- build.gradle.kts
```
