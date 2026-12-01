가package com.na.project.domain.order.dto;

import com.na.project.domain.order.entity.Order;
import com.na.project.domain.order.entity.OrderStatus;

public record CheckoutResponse(
	Long orderId,
	String orderName,
	int totalAmount,
	OrderStatus status
) {
	public static CheckoutResponse from(Order order) {
		return new CheckoutResponse(
			order.getId(),
			order.getOrderName(),
			order.calculateTotalPrice(),
			order.getStatus()
		);
	}
}
