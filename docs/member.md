# Member 도메인

고객 (회원) 기능과 관리자용 고객 조회 API를 담당하는 도메인입니다.
회원가입, 본인 조회·수정, 비밀번호 변경, 탈퇴 (soft delete)를 제공합니다.

## API 한눈에 보기

| 기능                    | Method | URL                         | 인증   | 응답                               | 상태      |
|-------------------------|--------|-----------------------------|--------|------------------------------------|-----------|
| 회원가입                | POST   | `/members/signup`           | 불필요 | 201 (본문 없음)                    | 완료      |
| 본인 조회               | GET    | `/members/me`               | 회원   | 200 `MemberResponse`               | 완료      |
| 본인 수정               | PUT    | `/members/me/profile`       | 회원   | 200 `MemberResponse`               | 완료      |
| 비밀번호 변경           | PATCH  | `/members/me/password`      | 회원   | 204                                | 완료      |
| 탈퇴                    | DELETE | `/members/me`               | 회원   | 204                                | 완료      |
| 고객 단건 조회 (관리자) | GET    | `/admin/members/{memberId}` | 관리자 | 200 `MemberResponse`               | 구현 완료 |
| 고객 전체 조회 (관리자) | GET    | `/admin/members`            | 관리자 | 200 `PageResponse<MemberResponse>` | 구현 완료 |

- 고객 로그인 (`POST /auth/members/login`)은 팀 공통 인증 코드 (`AuthMemberController`)가 담당합니다.
- "완료"는 Postman으로 정상 흐름과 주요 오류 응답을 확인했다는 뜻입니다.

## 인증과 권한

- 로그인으로 받은 토큰을 `Authorization: Bearer {토큰}` 헤더에 담아 보냅니다. 토큰 유효 시간은 30분입니다.
- `/members/signup`만 인증 없이 호출할 수 있습니다. 나머지 `/members/**`는 `ROLE_MEMBER`가 필요하고, 관리자 토큰으로는 회원 API를 호출할 수 없습니다.
- 컨트롤러는 로그인한 회원의 ID를 `@AuthenticationPrincipal Long memberId`로 받습니다. JwtFilter가 토큰을 검증한 뒤 SecurityContext에 Long 타입 ID를
  저장합니다. 요청 본문이나 경로로 `memberId`를 받지 않기 때문에 다른 회원의 정보에는 접근할 수 없습니다.
- `/admin/**`는 `CS`, `OPERATOR`, `SUPER` 권한이 SecurityConfig에서 통과되고, `AdminMemberController`는
  `@PreAuthorize("hasAnyRole('OPERATOR', 'CS')")`로 한 번 더 제한합니다.

## 요청·응답 예시

### 회원가입 `POST /members/signup`

```json
{
  "name": "홍길동",
  "email": "hong@test.com",
  "password": "test1234",
  "phoneNumber": "010-1234-5678"
}
```

응답: `201 Created` (본문 없음)

### 본인 수정 `PUT /members/me/profile`

```json
{
  "name": "김철수",
  "phoneNumber": "010-9999-8888"
}
```

### 비밀번호 변경 `PATCH /members/me/password`

```json
{
  "currentPassword": "test1234",
  "newPassword": "newpass5678"
}
```

응답: `204 No Content`

### 회원 정보 응답 `MemberResponse`

```json
{
  "id": 1,
  "name": "홍길동",
  "email": "hong@test.com",
  "phoneNumber": "010-1234-5678",
  "createdAt": "2026-12-01T10:00:00",
  "updatedAt": "2026-12-01T10:00:00"
}
```

### 관리자 전체 조회 `GET /admin/members?page=0&size=10`

페이지는 0부터 시작하고, 기본값은 10개씩 가입 최신순 (`createdAt` 내림차순)입니다.

```json
{
  "contents": [
    {
      "id": 1,
      "name": "홍길동",
      "...": "..."
    }
  ],
  "currentPage": 0,
  "pageSize": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

## 회원가입 검증 규칙

| 필드        | 규칙                                                 |
|-------------|------------------------------------------------------|
| name        | 필수, 2~20자                                         |
| email       | 필수, 이메일 형식, 50자 이내, 앞뒤 공백 제거 후 저장 |
| password    | 필수, 4~100자, 영문과 숫자를 각각 1자 이상 포함      |
| phoneNumber | 필수, 20자 이내, `010-1234-5678` 형식(하이픈 포함)   |

비밀번호 변경의 `newPassword`도 회원가입의 비밀번호와 같은 규칙입니다.

## 오류 응답

모든 오류는 팀 공통 형식으로 응답합니다. 요청 값 검증에 실패하면 `fieldErrors`가 함께 옵니다.

```json
{
  "code": "AC001",
  "message": "이미 사용중인 이메일입니다.",
  "timestamp": "2026-12-01T10:00:00.000"
}
```

| 상황                                   | HTTP      | 코드            |
|----------------------------------------|-----------|-----------------|
| 이메일 중복                            | 409       | `AC001`         |
| 전화번호 중복                          | 409       | `AC002`         |
| 현재 비밀번호 불일치                   | 400       | `AC004`         |
| 회원을 찾을 수 없음 (탈퇴한 회원 포함) | 404       | `M003`          |
| 요청 값 검증 실패                      | 400       | `G002`          |
| 인증되지 않음 / 권한 없음              | 401 / 403 | `G006` / `G007` |

현재 비밀번호가 틀렸을 때 401이 아니라 400을 쓴 이유는, 클라이언트가 401을 "로그인이 풀렸다"로 해석해서 로그아웃 처리하는 경우를 피하기 위해서입니다.

## 데이터 모델

`members` 테이블 (`Member` 엔티티, `SoftDeleteBaseEntity` 상속)

| 컬럼         | 타입         | 제약                       |
|--------------|--------------|----------------------------|
| id           | BIGINT       | PK, AUTO_INCREMENT         |
| name         | VARCHAR(20)  | NOT NULL                   |
| password     | VARCHAR(255) | NOT NULL, BCrypt 암호화 값 |
| email        | VARCHAR(50)  | NOT NULL, UNIQUE           |
| phone_number | VARCHAR(20)  | NOT NULL, UNIQUE           |
| created_at   | DATETIME     | NOT NULL, JPA Auditing     |
| updated_at   | DATETIME     | NOT NULL, JPA Auditing     |
| deleted_at   | DATETIME     | NULL, 탈퇴 시각            |

## 탈퇴 (soft delete)

- 탈퇴하면 행을 지우지 않고 `deleted_at`에 현재 시각을 넣습니다. (`SoftDeleteBaseEntity.delete()`)
- 조회, 수정, 비밀번호 변경, 탈퇴는 `findByIdAndDeletedAtIsNull`로 회원을 찾기 때문에 탈퇴한 회원은 `M003`(404)이 됩니다.
- 로그인도 `findByEmailAndDeletedAtIsNull`로 탈퇴한 회원을 제외합니다.
- 이메일과 전화번호가 UNIQUE라서 탈퇴한 회원의 이메일·전화번호로는 다시 가입할 수 없습니다.

## 패키지 구조

```
domain/member
|-- controller
|   |-- MemberController.java        # /members/** (가입, 본인 조회·수정, 비밀번호 변경, 탈퇴)
|   `-- AdminMemberController.java   # /admin/members/** (관리자용 조회)
|-- dto
|   |-- MemberSignupRequest.java
|   |-- MemberUpdateRequest.java
|   |-- MemberPasswordUpdateRequest.java
|   `-- MemberResponse.java
|-- entity
|   `-- Member.java
|-- repository
|   `-- MemberRepository.java
`-- service
    `-- MemberService.java           # 일반/관리자 API 모두 하나의 서비스에서 처리
```

## 테스트

`MemberServiceTest` (Mockito 단위 테스트, 15개)

```bash
./gradlew test --tests "*MemberServiceTest"
```

| 영역           | 확인하는 것                                                                                  |
|----------------|----------------------------------------------------------------------------------------------|
| 회원가입       | 비밀번호를 암호화해서 저장, 이메일·전화번호 중복 차단                                        |
| 본인 조회·수정 | 탈퇴했거나 없는 회원은 `M003`, 전화번호를 바꾸지 않으면 중복 검사 생략, 중복이면 값이 그대로 |
| 비밀번호 변경  | 현재 비밀번호 확인, 틀리면 새 비밀번호를 암호화하지 않음                                     |
| 탈퇴           | 삭제 호출 없이 `deletedAt`만 채움                                                            |
| 관리자 조회    | 단건 조회, `PageResponse` 변환                                                               |

## 설계 결정

- 비밀번호는 `PasswordEncoder`(BCrypt)로 암호화해서 저장하고, 응답에는 포함하지 않습니다.
- 전화번호 중복 검사는 전화번호를 바꾸는 경우에만 합니다. 같은 번호로 수정할 때 자기 자신과 충돌하지 않게 하려는 것입니다.
- 비밀번호 변경은 현재 비밀번호를 확인한 뒤에만 허용합니다.
- 관리자 조회는 탈퇴한 회원을 제외합니다.

## 제한과 TODO

- 탈퇴한 회원의 이메일·전화번호로는 재가입할 수 없습니다.
- 토큰은 서버에서 무효화하지 않습니다. 비밀번호를 바꾸거나 탈퇴해도 이미 발급된 토큰은 만료 (30분) 전까지 유효합니다. 탈퇴한 회원은 조회 시 `M003`으로 막힙니다.
- 이메일 길이가 테이블 명세서 (30자)와 코드 (50자)가 다릅니다. 명세서와 맞춰야 합니다.
- 동시에 같은 이메일로 가입하면 중복 검사를 통과한 뒤 DB 유니크 제약에서 막히는데, 이 경우 현재는 공통 예외 핸들러가 500으로 응답합니다. `DataIntegrityViolationException` 처리가
  필요합니다.
- 관리자 조회 API는 관리자 로그인이 머지된 뒤 관리자 토큰으로 확인할 예정입니다. `@PreAuthorize`에 `SUPER`를 포함할지도 정해야 합니다.