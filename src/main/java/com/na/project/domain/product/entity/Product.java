package com.na.project.domain.product.entity;

import java.time.LocalDateTime;

import com.na.project.global.entity.BaseEntity;
import com.na.project.global.entity.SoftDeleteBaseEntity;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

/**
 * 상품 정보를 나타내는 엔티티입니다.
 */
@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor
public class Product extends SoftDeleteBaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 200)
	private String name;

	@Column(nullable = false, columnDefinition = "int UNSIGNED")
	private int price;

	@Column(nullable = false, columnDefinition = "int UNSIGNED DEFAULT 0")
	private int stock = 0;

	@Column(columnDefinition = "TEXT")
	private String description;

	/**
	 * 상품의 기본 속성(이름, 가격, 재고, 설명)을 검증 후 설정합니다.
	 *
	 * @param name 상품명
	 * @param price 상품 가격
	 * @param stock 상품 재고 수량
	 * @param description 상품 설명
	 * @throws IllegalArgumentException 가격 또는 재고가 0 미만인 경우
	 */
	public void configureProduct(String name, int price, int stock, String description) {
		if (price < 0) {
			throw new IllegalArgumentException("가격은 0 이상이어야 합니다.");
		}
		if (stock < 0) {
			throw new IllegalArgumentException("재고는 0 이상이어야 합니다.");
		}
		this.name = name;
		this.price = price;
		this.stock = stock;
		this.description = description;
	}

	/**
	 * 상품 정보를 수정합니다.
	 *
	 * @param name 수정할 상품명
	 * @param price 수정할 가격
	 * @param stock 수정할 재고 수량
	 * @param description 수정할 상품 설명
	 * @throws IllegalArgumentException 가격 또는 재고가 0 미만인 경우
	 */
	public void update(String name, int price, int stock, String description) {
		configureProduct(name, price, stock, description);
	}

	// 재고 줄이는 메서드
	public void deductStock(int quantity) {
		if (quantity <= 0) {
			throw new CustomException(ErrorCode.INVALID_QUANTITY);
		}
		if (quantity > this.stock) {
			throw new CustomException(ErrorCode.INSUFFICIENT_STOCK);
		}
		this.stock -= quantity;
	}

	// 재고 복구 매서드
	public void restoreStock(int quantity) {
		if (quantity <= 0) {
			throw new CustomException(ErrorCode.INVALID_QUANTITY);
		}
		this.stock += quantity;
	}

}