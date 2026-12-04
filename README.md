# 커머스 결제 시스템 (미정)

> 스파르타 내일배움캠프 실시간 커머스 개발자 양성 과정 · Spring 6기
> 회원 · 상품 · 장바구니 · 주문 · 결제 · 환불 · 관리자 기능을 갖춘 커머스 백엔드 API

<!-- TODO: 배포 주소 추가 -->

---

## 목차
1. [팀 소개](#팀-소개)
2. [기술 스택](#기술-스택)
3. [주요 기능](#주요-기능)
4. [핵심 흐름](#핵심-흐름)
5. [ERD](#erd)
6. [API 명세](#api-명세)
7. [실행 방법](#실행-방법)
8. [파트별 상세 문서](#파트별-상세-문서)
9. [트러블슈팅](#트러블슈팅)
10. [협업 규칙](#협업-규칙)


---

## 팀 소개

| 이름 | 역할 | 담당 |
|---|---|---|
| 이정현 | 발표자료 제작 담당 | 인증/인가(JWT, Security), 관리자 API, 배포(AWS) |
| 정재원 | 부리더| 상품, 장바구니, 주문 |
| 문성제 | 리더| 회원, 결제 취소(환불) |
| 김명현 | 발표자료 제작 담당| 웹훅, 주문 지원, API 문서화(Swagger), 발표 |
| 김다현 | 기록 담당| 결제(PortOne 연동, 결제 확정·조회), 문서화(회의록, README) |

---

## 기술 스택

| 분류 | 사용 기술 |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2, Spring Data JPA, Spring Security |
| Database | MySQL 8.4 (Docker), H2 (테스트) |
| 인증 | JWT |
| 결제 | PortOne V2 (KG이니시스 테스트 채널) |
| 문서화 | Swagger (springdoc-openapi)  |
| 배포 · CI | AWS, AWS Parameter Store, GitHub Actions |
| 협업 | GitHub, Notion, Slack |

---

## 주요 기능

### 회원 · 인증
- 가입(이메일·전화번호 중복 확인), 본인 조회, 프로필·비밀번호 수정, 탈퇴(Soft Delete + 마스킹)
- 회원·관리자 로그인 분리(JWT), /admin/**은 관리자 전용, @PreAuthorize로 역할별 접근 제어

### 관리자
- 가입 후 SUPER 승인(PENDING → ACTIVE), 역할(CS·OPERATOR·SUPER)·상태 변경, 회원·관리자 조회(페이지네이션)

### 상품 · 장바구니 · 주문
- 상품: 목록 조회(전체, 단건), 상세 표시, 수량 조절
- 장바구니: 조회, 삭제, 수량 변경, 선택한 상품만 결제
- 주문: 생성, 조회(전체, 단건), 취소

### 결제 · 환불
- 결제 정보 생성, 결제 확정(PortOne 조회·금액 검증), 결제 조회, 결제 실패 처리, 환불

### 웹훅
- 서명 검증, 타임스탬프 검증, 멱등성 처리, 이벤트 타입에 따른 핸들러 구현

---

## 핵심 흐름
- 로그인 → 장바구니 담기 → 주문 생성 → 결제 → 결제 확정 → 결제 조회 → 환불

| 단계 | 하는 일 | 담당 파트 |
|---|---|---|
| 로그인 | JWT 발급 | 인증/인가 |
| 장바구니 | 상품 담기, 수량 변경 | 상품·장바구니 |
| 주문 생성 | 재고 차감, 결제(IN_PROGRESS) 생성, 결제 ID 발급 | 주문 · 결제 |
| 결제 | 브라우저에서 PortOne 결제창 | 결제 |
| 결제 확정 | 서버가 PortOne에 재조회해 금액 검증 후 확정 (Confirm API 또는 웹훅) | 결제 · 웹훅 |
| 환불 | PG 취소 후 결제·주문 상태 변경, 재고 복구 | 환불 |

```mermaid
sequenceDiagram
    actor U as 사용자
    participant S as 서버
    participant P as PortOne

    U->>S: 로그인
    S-->>U: JWT 발급
    U->>S: 장바구니 담기
    U->>S: 주문 생성
    Note over S: 재고 차감, 주문 생성,<br/>결제(IN_PROGRESS) 생성
    S-->>U: portonePaymentId, 금액
    U->>P: 결제창에서 결제
    U->>S: 결제 확정 요청
    S->>P: 결제 내역 재조회
    P-->>S: 상태, 금액
    Note over S: 금액 검증 → 결제 PAID, 주문 CONFIRMED
    P->>S: 웹훅 (Paid / Failed)
    Note over S: 같은 확정 로직, 먼저 온 요청만 처리
    U->>S: 환불 요청
    S->>P: 결제 취소
    Note over S: 결제 REFUNDED, 주문 취소, 재고 복구
```

---

## ERD
![ERD](docs/images/erd.png)

---

## API 명세
<!-- TODO: 배포 후 Swagger UI 주소로 교체 -->
- OpenAPI 명세: `docs/api/openapi.json`
- Swagger UI (로컬): 서버 실행 후 http://localhost:8080/swagger-ui/index.html

---

## 실행 방법

### 1. MySQL 실행 (Docker)
```
docker compose up -d
```

### 2. 환경변수 설정
실제 값은 코드·yaml·GitHub에 올리지 않고 로컬 환경변수(IntelliJ 실행 구성)에만 설정합니다. 배포 환경은 AWS Parameter Store를 사용합니다.

| 이름 | 설명 |
|---|---|
| `JWT_SECRET` | JWT 서명 키 (32바이트 이상) |
| `PORTONE_API_SECRET` | PortOne V2 API Secret |
| `PORTONE_STORE_ID` | PortOne 상점 ID |
| `PORTONE_CHANNEL_KEY` | PortOne 채널 키 |
| `PORTONE_WEBHOOK_SECRET` | PortOne 웹훅 시크릿 |

### 3. 서버 실행
```
./gradlew bootRun
```

---

## 파트별 상세 문서
각 파트의 기능, 설계 포인트, 주요 API는 아래 문서에 정리했습니다.

| 파트 | 담당 | 문서 |
|---|---|---|
| 회원 | 문성제 | [docs/member.md](docs/member.md) |
| 인증/인가 · 관리자 | 이정현 | [docs/auth.md](docs/auth.md) |
| 상품 · 장바구니 · 주문 | 정재원 | [docs/product-order.md](docs/product-order.md) |
| 결제 | 김다현 | [docs/payment.md](docs/payment.md) |
| 환불 | 문성제 | <!-- TODO: 파일명 확인 (member.md에 포함 또는 refund.md) --> |
| 웹훅 | 김명현 | [docs/webhook.md](docs/webhook.md) |

---

## 트러블슈팅
[트러블슈팅 모음](docs/troubleshooting.md)

<!-- TODO: 파트별 대표 1개씩 요약 추가 -->
| 파트 | 주제 | 요약 |
|---|---|---|
| 결제 | 결제 확정과 웹훅 동시 도착 | 조건부 UPDATE로 한 번만 확정. 동시성 테스트와 통합 테스트로 검증 |
| 환불 | PG 취소 성공 후 DB 반영 실패 | PG 취소를 먼저 하고 성공 시 DB 반영. 재요청 시 PortOne "이미 취소됨(409)"이면 DB만 맞춤 |


---

## 협업 규칙

### 브랜치
- `main` ← `develop` ← `feature/{이슈번호}/{작업}`, `bugfix/...`, `refactor/...`
- PR은 `develop`으로, Squash and merge

### 커밋 메시지
```
body(본문, 생략 가능)
간단하게 이번 커밋의 작업내역

Resolves : #issueNo, ...(해결한 이슈 , 생략 가능)


See also : #issueNo, ...(참고 이슈, 생략 가능)


feat: #1, auth 회원가입 로직 구현
```

### 시크릿 관리
- 실제 키·시크릿은 환경변수로만, yaml에는 `${이름:}` 형식
- 유출 시 즉시 재발급