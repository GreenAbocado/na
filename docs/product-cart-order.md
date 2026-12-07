# 상품 · 장바구니 · 주문

> 담당: 정재원
> 상품, 장바구니, 주문 도메인을 담당합니다.
> 상품 조회·관리, 장바구니 담기·수정·삭제·조회, 체크아웃·주문 생성·조회·취소 및 결제 어댑터 연동을 제공합니다.

## API 한눈에 보기

| 기능 | Method | URL                        | 인증 | 응답          | 상태          |
|---|---|----------------------------|---|---------------|---------------|
| 상품 등록 | `POST` | `/admin/products`          | `ROLE_SUPER` | `201 Created` | `완료`        |
| 상품 전체 조회 | `GET` | `/products`                | 공개/인증 없음 | `200 OK`      | `완료` |
| 상품 단건 조회 | `GET` | `/products/{id}`           | 공개/인증 없음 | `200 OK`      | `완료` |
| 상품 수정 | `PUT` | `/admin/products/{id}`           | `ROLE_SUPER` | `200 OK`      | `완료` |
| 상품 삭제 | `DELETE` | `/admin/products/{id}`           | `ROLE_SUPER` | `200 OK`      | `완료` |
| 장바구니 상품 추가 | `POST` | `/cart/items`              | 회원 | `200 OK`      | `완료` |
| 장바구니 조회 | `GET` | `/cart/items`              | 회원 | `200 OK`      | `완료` |
| 장바구니 수량 수정 | `PATCH` | `/cart/items/{itemId}`     | 회원 | `200 OK`      | `완료` |
| 장바구니 상품 삭제 | `DELETE` | `/cart/items/{itemId}`     | 회원 | `200 OK`      | `완료` |
| 주문 체크아웃 생성 | `POST` | `/orders/checkout`         | 회원 | `201 Created`         | `완료` |
| 주문 전체 조회 | `GET` | `/orders`                  | 회원 | `200 OK`      | `완료` |
| 주문 단건 조회 | `GET` | `/orders/{orderId}`        | 회원 | `200 OK`      | `완료` |
| 주문 취소 | `PATCH` | `/orders/{orderId}/cancel` | 회원 | `200 OK`        | `완료` |


## 인증과 권한

- 인증된 회원 요청 기준으로 장바구니 및 주문 처리를 수행하며, 인가 실패 시 `G006` (401) / `G007` (403) 공통 오류 형식으로 응답합니다.
- 상품 등록/수정 등 관리자·판매자 권한 필요 여부는 컨트롤러/보안 설정 기준으로 맞춰 보완합니다.

## 요청·응답 예시

## 상품

### 상품 등록 `POST /admin/products`

```json
{
  "name": "무선 마우스",
  "price": 29000,
  "stock": 50,
  "description": "저소음 무선 마우스",
  "status": "ON_SALE"
}
```

### 상풀 등록 응답: `201 Created`
```json
{
  "id": 1,
  "name": "무선 마우스",
  "price": 29000,
  "stock": 50,
  "description": "저소음 무선 마우스",
  "status": "ON_SALE"
}
```

### 상품 수정: `PUT /admin/products/{id}`
```json
{
  "name": "무선 마우스 프로",
  "price": 34000,
  "stock": 30,
  "description": "인체공학 무선 마우스",
  "status": "ON_SALE"
}
```
### 상품 수정 응답: `200 OK`
```json
{
  "id": 1,
  "name": "무선 마우스 프로",
  "price": 34000,
  "stock": 30,
  "description": "인체공학 무선 마우스",
  "status": "ON_SALE"
}
```

### 상품 전체 조회 `GET /products`
### 조회 응답: `200 OK`
```json
[
  {
    "id": 1,
    "name": "무선 마우스",
    "price": 29000,
    "stock": 50,
    "description": "저소음 무선 마우스",
    "status": "ON_SALE"
  },
  {
    "id": 2,
    "name": "기계식 키보드",
    "price": 89000,
    "stock": 20,
    "description": "적축 유선 키보드",
    "status": "ON_SALE"
  }
]
```
### 상품 단건 조회 `GET /products/{id}`
### 조회 응답: `200 OK`
```json
{
  "id": 1,
  "name": "무선 마우스",
  "price": 29000,
  "stock": 50,
  "description": "저소음 무선 마우스",
  "status": "ON_SALE"
}
```

### 상품 삭제 `DELETE /admin/products/{id}`
### 응답: `204 OK`

---
## 장바구니

### 장바구니 상품 추가 `POST /cart/items`
```json
{
  "productId": 1,
  "quantity": 2
}
```
### 응답 `200 OK`
```json
{
  "cartItemId": 1
}
```
### 장바구니 조회`GET /cart/items`
```json
[
  {
    "id": 1,
    "productId": 1,
    "productName": "무선 마우스",
    "price": 29000,
    "quantity": 2,
    "stock": 50
  }
]
```

### 장바구니 수량 수정 `PATCH /cart/items/{itemsId}`

```json
{
  "quantity": 3
}
```
### 응답: `200 OK `

### 장바구니 상품 삭제 `DELETE /cart/items/{itemId}`
### 응답: `200 OK`

---

## 주문
### 주쿤 체크아웃 생성 `POST /orders/checkout`
```json
{
  "cartItemIds": [10, 11]
}
```
### 응답: `201 Created`
```json
{
  "orderId": 100,
  "portonePaymentId": "pay_20261207_001",
  "totalPrice": 58000,
  "orderName": "무선 마우스 외 1건",
  "status": "PENDING"
}
```

### 주문 조회 `GET /orders`
### 응답: `200 OK`
```json
[
  {
    "orderId": 100,
    "paymentId": "pay_20261207_001",
    "totalPrice": 58000,
    "status": "PENDING_PAYMENT",
    "orderName": "무선 마우스 외 1건",
    "createdAt": "2026-12-07T01:30:00",
    "orderItems": [
      {
        "productName": "무선 마우스",
        "orderPrice": 29000,
        "quantity": 2
      }
    ]
  },
  {
    "orderId": 101,
    "paymentId": "pay_20261207_002",
    "totalPrice": 89000,
    "status": "CONFIRMED",
    "orderName": "기계식 키보드",
    "createdAt": "2026-12-07T01:32:00",
    "orderItems": [
      {
        "productName": "기계식 키보드",
        "orderPrice": 89000,
        "quantity": 1
      }
    ]
  }
]
```
### 주문 단건 조회 GET `/orders/{orderId}`
### 응답: `200 OK`
```json
{
  "orderId": 100,
  "paymentId": "pay_20261207_001",
  "totalPrice": 58000,
  "status": "PENDING_PAYMENT",
  "orderName": "무선 마우스 외 1건",
  "createdAt": "2026-12-07T01:30:00",
  "orderItems": [
    {
      "productName": "무선 마우스",
      "orderPrice": 29000,
      "quantity": 2
    }
  ]
}
```
### 주문 취소 `PATCH /orders/{orderId}/cancel`
### 응답: `200 OK`

---

## 요청 값 검증 규칙

| 대상 | 필드 | 규칙 |
|---|---|---|
| 상품 등록·수정 | `name` | 필수(`@NotBlank`), 200자 이내 |
| 상품 등록·수정 | `price` | 0 이상(`@Min(0)`) |
| 상품 등록·수정 | `stock` | 0 이상(`@Min(0)`) |
| 상품 등록·수정 | `status` | 필수(`@NotNull`, `ProductStatus` 값) |
| 장바구니 추가 | `productId` | 필수(`@NotNull`) |
| 장바구니 추가·수정 | `quantity` | 1 이상(`@Min(1)`) |
| 주문 체크아웃 | `cartItemIds` | `null`인 경우 빈 리스트(`List.of()`)로 기본 초기화(별도 Bean Validation 제약 없음) |

## 오류 응답

모든 오류는 팀 공통 형식으로 응답합니다. 요청 값 검증(`BindException`)에 실패하면 `fieldErrors`가 함께 옵니다.

```json
{
  "code": "P002",
  "message": "재고가 부족합니다.",
  "timestamp": "2026-12-01T10:00:00.000"
}
```
| 상황 | HTTP | 코드 |
|---|---|---|
| 유효하지 않은 수량 (상품) | 400 | `P001` |
| 재고 부족 | 400 | `P002` |
| 판매 상태 필수 | 400 | `P003` |
| 존재하지 않는 상품 | 404 | `P004` |
| 장바구니 항목을 찾을 수 없음 | 404 | `C001` |
| 장바구니 수량 1 미만 | 400 | `C002` |
| 장바구니가 비어 있음 | 400 | `C003` |
| 주문을 찾을 수 없음 (타 회원 주문 접근 포함) | 404 | `O001` |
| 주문 항목을 찾을 수 없음 | 404 | `O002` |
| 현재 주문 상태에서 상태 변경 불가 | 400 | `O003` |
| 동시 요청 낙관적 락 충돌 (재시도 초과) | 409 | `G010` |
| DB 무결성 위반 | 409 | `G009` |
| 요청 값 검증 실패 | 400 | `G002` |
| 인증되지 않음 / 권한 없음 | 401 / 403 | `G006` / `G007` |

타 회원의 주문을 단건 조회하거나 취소하려 할 때 403 대신 `O001`(404)을 반환해 다른 회원의 주문 ID 존재 여부를 노출하지 않도록 처리했습니다.

## 데이터 모델

`products` / `cart_items` / `orders` / `order_items` 테이블 (`SoftDeleteBaseEntity` 상속)

### `products` 테이블

| 컬럼명 | 필드명 | Java 타입 | DB 타입 (MySQL 기준) | Null 허용 | 기본값 | 제약조건 / 비고 |
|---|---|---|---|---|---|---|
| `id` | `id` | `Long` | `BIGINT` | N | `AUTO_INCREMENT` | **PK**, `@GeneratedValue(strategy = GenerationType.IDENTITY)` |
| `name` | `name` | `String` | `VARCHAR(200)` | N | `-` | 상품명, 최대 200자 |
| `price` | `price` | `int` | `INT UNSIGNED` | N | `-` | 상품 가격, 생성자에서 0 미만 시 예외 발생 |
| `stock` | `stock` | `int` | `INT UNSIGNED DEFAULT 0` | N | `0` | 재고 수량, 생성자에서 0 미만 시 예외 발생 |
| `description` | `description` | `String` | `TEXT` | Y | `-` | 상품 상세 설명 |
| `created_at` | `createdAt` | `LocalDateTime` | `DATETIME(6)` | N | `CURRENT_TIMESTAMP` | 데이터 등록 일시 |
| `updated_at` | `updatedAt` | `LocalDateTime` | `DATETIME(6)` | N | `CURRENT_TIMESTAMP` | 데이터 최종 수정 일시 |
| `deleted_at` | `deletedAt` | `LocalDateTime` | `DATETIME(6)` | Y | `NULL` | 상품 삭제 시 반영 |

### `cart_items` 테이블

| 컬럼명 | 엔티티 필드 | Java 타입 | DB 타입 (MySQL) | Null 허용 | 기본값 | 제약조건 / 비고 |
|---|---|---|---|---|---|---|
| `id` | `id` | `Long` | `BIGINT` | N | `AUTO_INCREMENT` | **PK**, `@GeneratedValue(strategy = GenerationType.IDENTITY)` |
| `member_id` | `member` (`memberId`) | `Long` | `BIGINT` | N | `-` | **FK**, 회원 (`members.id`) 참조 |
| `product_id` | `product` (`productId`) | `Long` | `BIGINT` | N | `-` | **FK**, 상품 (`products.id`) 참조 |
| `quantity` | `quantity` | `int` | `INT` | N | `1` | 1 이상, 동일 (`member_id`, `product_id`) 추가 시 수량 합산 |
| `created_at` | `createdAt` | `LocalDateTime` | `DATETIME(6)` | N | `CURRENT_TIMESTAMP` | 데이터 등록 일시 |
| `updated_at` | `updatedAt` | `LocalDateTime` | `DATETIME(6)` | N | `CURRENT_TIMESTAMP` | 데이터 수정 일시 |

### `orders` 테이블 (`SoftDeleteBaseEntity` 상속)

| 컬럼명 | 엔티티 필드 | Java 타입 | DB 타입 (MySQL) | Null 허용 | 기본값 | 제약조건 / 비고 |
|---|---|---|---|---|---|---|
| `id` | `id` | `Long` | `BIGINT` | N | `AUTO_INCREMENT` | **PK**, `@GeneratedValue(strategy = GenerationType.IDENTITY)` |
| `member_id` | `member` (`memberId`) | `Long` | `BIGINT` | N | `-` | **FK**, 회원 (`members.id`) 참조, 주문한 회원 |
| `total_price` | `totalPrice` | `int` | `INT UNSIGNED` | N | `-` | 스냅샷 합계 (`SUM(order_price * quantity)`), 주문 생성 시 서버가 계산하며 이후 불변 |
| `status` | `status` | `ENUM(OrderStatus)` | `VARCHAR(20)` | N | `'PENDING_PAYMENT'` | 상태 머신 (`PENDING_PAYMENT` → `CONFIRMED` → `CANCELLED`) |
| `created_at` | `createdAt` | `LocalDateTime` | `DATETIME(6)` | N | `CURRENT_TIMESTAMP` | 데이터 등록 일시 |
| `updated_at` | `updatedAt` | `LocalDateTime` | `DATETIME(6)` | N | `CURRENT_TIMESTAMP` | 데이터 수정 일시 |
| `deleted_at` | `deletedAt` | `LocalDateTime` | `DATETIME(6)` | Y | `NULL` | 주문 삭제 시 삭제 시각 기록 |

### `order_items` 테이블 (`SoftDeleteBaseEntity` 상속)

| 컬럼명 | 엔티티 필드 | Java 타입 | DB 타입 (MySQL) | Null 허용 | 기본값 | 제약조건 / 비고 |
|---|---|---|---|---|---|---|
| `id` | `id` | `Long` | `BIGINT` | N | `AUTO_INCREMENT` | **PK**, `@GeneratedValue(strategy = GenerationType.IDENTITY)` |
| `order_id` | `order` (`orderId`) | `Long` | `BIGINT` | N | `-` | **FK**, 주문 (`orders.id`) 참조 (`@ManyToOne` 연관관계 주인) |
| `product_id` | `product` (`productId`) | `Long` | `BIGINT` | N | `-` | **FK**, 상품 (`products.id`) 참조 |
| `product_name` | `productName` | `String` | `VARCHAR(200)` | N | `-` | 주문 시점 상품명 (200자 제한) |
| `order_price` | `orderPrice` | `int` | `INT` | N | `-` | 주문 시점 단가 스냅샷 (이후 상품 가격 변경과 무관하게 유지) |
| `quantity` | `quantity` | `int` | `INT` | N | `-` | 주문 수량 (1 이상) |
| `created_at` | `createdAt` | `LocalDateTime` | `DATETIME(6)` | N | `CURRENT_TIMESTAMP` | 데이터 등록 일시 |
| `updated_at` | `updatedAt` | `LocalDateTime` | `DATETIME(6)` | N | `CURRENT_TIMESTAMP` | 데이터 수정 일시 |
| `deleted_at` | `deletedAt` | `LocalDateTime` | `DATETIME(6)` | Y | `NULL` | 주문 상세 삭제 시 삭제 시각 기록 |

## 주문 상태 전이와 soft delete

- `Product`, `Order`, `OrderItem`은 삭제 시 물리 삭제 대신 `deleted_at` 시각을 기록하며, `Product` 생성자에서 `price`와 `stock`이 0 미만일 때 예외가 발생합니다.
- 주문 상태(`OrderStatus`)는 엔티티 내부의 `canTransitTo` 메서드로 전이 가능 여부를 검증합니다.
    - `PENDING_PAYMENT` → `CONFIRMED`, `CANCELLED` 가능
    - `CONFIRMED` → `CANCELLED` 가능
    - `CANCELLED` → 다른 상태로 전이 불가 (`O003` 예외 발생)

## 패키지 구조

```text
domain
|-- product
|   |-- controller
|   |   |-- AdminProductController.java 
|   |   `-- ProductController.java           
|   |-- dto
|   |   |-- ProductCreateRequest.java
|   |   |-- ProductUpdateRequest.java
|   |   `-- ProductResponse.java
|   |-- entity
|   |   |-- Product.java
|   |   `-- ProductStatus.java
|   |-- repository
|   |   `-- ProductRepository.java
|   `-- service
|       `-- ProductService.java
|-- cart
|   |-- controller
|   |   `-- CartItemController.java          
|   |-- dto
|   |   |-- CartItemAddRequest.java
|   |   |-- CartItemUpdateRequest.java
|   |   |-- CartItemAddResponse.java
|   |   `-- CartItemResponse.java
|   |-- entity
|   |   `-- CartItem.java
|   |-- facade
|   |   `-- CartItemFacade.java
|   |-- repository
|   |   `-- CartItemRepository.java
|   `-- service
|       `-- CartItemService.java
`-- order
    |-- adapter
    |   `-- OrderPaymentAdapter.java         
    |-- controller
    |   `-- OrderController.java             
    |-- dto
    |   |-- OrderCheckoutRequest.java
    |   |-- CheckoutResponse.java
    |   |-- OrderCheckoutResponse.java
    |   |-- OrderResponse.java
    |   `-- OrderItemResponse.java
    |-- entity
    |   |-- Order.java
    |   |-- OrderItem.java
    |   `-- OrderStatus.java
    |-- facade
    |   `-- OrderFacade.java                 
    |-- repository
    |   `-- OrderRepository.java
    `-- service
        `-- OrderService.java
```

## 테스트

`OrderConcurrencyTest` 및 도메인 단위/통합 테스트 

```bash
./gradlew test --tests "*OrderConcurrencyTest*"
```

| 영역 | 확인하는 것                                                 |
|---|-------------------------------------------------------------|
| 주문 동시성 | 동시 주문 요청 시 낙관적 락 충돌 재시도 및 재고 정합성 검증 |

## 설계 결정

- `CartItemFacade`와 `OrderFacade`를 두어 상품·장바구니·주문·결제 등 다중 도메인 협업 흐름을 서비스 계층과 분리했습니다.
- `OrderPaymentAdapter`로 주문 도메인과 결제 연동 계층의 의존성을 분리했습니다.
- 장바구니에 동일한 `(member_id, product_id)` 조합의 상품을 추가할 때 새 행을 만들지 않고 기존 항목의 수량을 합산하도록 구성했습니다.
- `OrderItem`은 주문 생성 시점의 상품명과 가격을 스냅샷으로 저장해, 이후 상품 정보가 수정되더라도 기존 주문 내역이 바뀌지 않도록 설계했습니다.
- 주문 생성 시 `ObjectOptimisticLockingFailureException`이 발생하면 `OrderFacade`에서 최대 3회까지 선형 백오프로 재시도하고, 최종 실패 시 409으로 응답합니다.
- 주문 취소 시 주문 상태를 `CANCELLED`로 변경하고, 주문 항목별 수량만큼 상품 재고를 복구합니다.

