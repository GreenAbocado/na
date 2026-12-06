-- 초기 테이블 세팅
-- (이후 변경사항마다 버전별로 따로 파일을 나눠 작성)
-- 이름 형식: V날짜_시간__제목.sql

CREATE TABLE members
(
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(20)  NOT NULL,
    phone_number VARCHAR(20)  NOT NULL UNIQUE,
    email        VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    deleted_at   DATETIME(6)
) DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE admins
(
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(20)  NOT NULL,
    phone_number VARCHAR(20)  NOT NULL UNIQUE,
    email        VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    role         VARCHAR(20)  NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    version      BIGINT       NOT NULL,
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    deleted_at   DATETIME(6)
) DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE products
(
    id          BIGINT                                 NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(200)                           NOT NULL,
    description TEXT,
    price       INT                                    NOT NULL,
    stock       INT                                    NOT NULL,
    status      ENUM ('HIDDEN', 'ON_SALE', 'SOLD_OUT') NOT NULL,
    version     BIGINT                                 NOT NULL,
    created_at  DATETIME(6)                            NOT NULL,
    updated_at  DATETIME(6)                            NOT NULL,
    deleted_at  DATETIME(6)
) DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE orders
(
    id         BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    member_id  BIGINT      NOT NULL,
    status     VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    FOREIGN KEY (member_id) REFERENCES members (id)
) DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE order_items
(
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_id     BIGINT       NOT NULL,
    product_id   BIGINT       NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    order_price  INT UNSIGNED NOT NULL,
    quantity     INT UNSIGNED NOT NULL,
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    deleted_at   DATETIME(6),
    FOREIGN KEY (order_id) REFERENCES orders (id),
    FOREIGN KEY (product_id) REFERENCES products (id)
) DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE cart_items
(
    id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    member_id  BIGINT       NOT NULL,
    product_id BIGINT       NOT NULL,
    quantity   INT UNSIGNED NOT NULL DEFAULT 1,
    created_at DATETIME(6)  NOT NULL,
    updated_at DATETIME(6)  NOT NULL,
    UNIQUE (member_id, product_id),
    FOREIGN KEY (member_id) REFERENCES members (id),
    FOREIGN KEY (product_id) REFERENCES products (id)
) DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE payments
(
    id                 BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_id           BIGINT      NOT NULL UNIQUE,
    portone_payment_id VARCHAR(70) NOT NULL UNIQUE,
    total_amount       INT         NOT NULL,
    status             VARCHAR(20) NOT NULL,
    paid_at            DATETIME(6),
    created_at         DATETIME(6) NOT NULL,
    updated_at         DATETIME(6) NOT NULL
) DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE refunds
(
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    payment_id  BIGINT       NOT NULL UNIQUE,
    reason      VARCHAR(500) NOT NULL,
    refunded_at DATETIME(6)  NOT NULL,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    FOREIGN KEY (payment_id) REFERENCES payments (id)
) DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE webhook_events
(
    id             BIGINT                                              NOT NULL AUTO_INCREMENT PRIMARY KEY,
    webhook_id     VARCHAR(200)                                        NOT NULL UNIQUE,
    type           VARCHAR(100)                                        NOT NULL,
    payload        TEXT                                                NOT NULL,
    status         ENUM ('FAILED', 'IGNORED', 'PROCESSED', 'RECEIVED') NOT NULL,
    failure_reason VARCHAR(500),
    finished_at    DATETIME(6),
    created_at     DATETIME(6)                                         NOT NULL,
    updated_at     DATETIME(6)                                         NOT NULL
) DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;