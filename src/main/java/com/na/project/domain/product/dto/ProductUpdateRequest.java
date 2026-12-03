package com.na.project.domain.product.dto;

import com.na.project.domain.product.entity.ProductStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 상품 수정 요청 DTO입니다.
 */
public record ProductUpdateRequest(
	@NotBlank(message = "상품명은 필수입니다.")
	@Size(max = 200, message = "상품명은 200자 이내여야 합니다.")
	String name,

	@Min(value = 0, message = "가격은 0 이상이어야 합니다.")
	int price,

	@Min(value = 0, message = "재고는 0 이상이어야 합니다.")
	int stock,

	String description,

	@NotNull(message = "판매 상태는 필수입니다.")
	ProductStatus status
) {
}