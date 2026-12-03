package com.na.project.domain.order.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.cart.entity.CartItem;
import com.na.project.domain.cart.repository.CartItemRepository;
import com.na.project.domain.member.entity.Member;
import com.na.project.domain.order.dto.OrderCheckoutRequest;
import com.na.project.domain.order.dto.OrderCheckoutResponse;
import com.na.project.domain.order.repository.OrderRepository;
import com.na.project.domain.order.dto.OrderItemResponse;
import com.na.project.domain.order.dto.OrderResponse;
import com.na.project.domain.order.entity.Order;
import com.na.project.domain.order.entity.OrderItem;
import com.na.project.domain.product.entity.Product;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

	private final OrderRepository orderRepository;

	@Transactional
	public Order createOrder(Member member, List<OrderItem> orderItems, int totalPrice) {
		Order order = new Order(member, orderItems);
		return orderRepository.save(order);
	}

	public List<Order> findOrderEntities(Long memberId) {
		return orderRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
	}

	public Order findOrderEntity(Long orderId) {
		return orderRepository.findByIdWithOrderItems(orderId)
			.orElseThrow(() -> new CustomException(ErrorCode.ORDER_NOT_FOUND));
	}

	public OrderResponse toResponse(Order order, String portonePaymentId) {
		List<OrderItemResponse> items = order.getOrderItems().stream()
			.map(oi -> new OrderItemResponse(oi.getProductName(), oi.getOrderPrice(), oi.getQuantity()))
			.toList();
		return new OrderResponse(
			order.getId(),
			portonePaymentId,
			order.calculateTotalPrice(),
			order.getStatus().name(),
			order.getOrderName(),
			order.getCreatedAt(),
			items
		);
	}

}
