package com.na.project.domain.order.dto;

import java.util.List;

import com.na.project.domain.order.entity.Order;
import com.na.project.domain.order.entity.OrderStatus;

public record CheckoutResponse(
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
