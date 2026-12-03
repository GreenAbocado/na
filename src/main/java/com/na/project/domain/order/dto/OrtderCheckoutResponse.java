package com.na.project.domain.order.dto;

import java.util.List;

public record OrtderCheckoutResponse(
	List<CheckoutItemResponse> items,
	int totalPrice
) {
	public record CheckoutItemResponse(
		Long productId,
		String productName,
		int price,
		int quantity,
		int subtotal
	) {}
}
