package com.na.project.domain.product.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

/**
 * 상품 수정 요청 DTO입니다.
 */
@Getter
@NoArgsConstructor
@RequiredArgsConstructor
public class ProductUpdateRequest {

	@NotBlank(message = "상품명은 필수입니다.")
	@Size(max = 200, message = "상품명은 200자 이내여야 합니다.")
	private final String name;

	@Min(value = 0, message = "가격은 0 이상이어야 합니다.")
	private final int price;

	@Min(value = 0, message = "재고는 0 이상이어야 합니다.")
	private final int stock;

	private final String description;
}