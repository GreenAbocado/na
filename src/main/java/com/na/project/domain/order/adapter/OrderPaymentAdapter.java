package com.na.project.domain.order.adapter;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.order.entity.Order;
import com.na.project.domain.order.entity.OrderItem;
import com.na.project.domain.order.repository.OrderRepository;
import com.na.project.domain.payment.port.OrderPaymentInfo;
import com.na.project.domain.payment.port.OrderPaymentPort;
import com.na.project.domain.product.entity.Product;
import com.na.project.domain.product.repository.ProductRepository;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Transactional
public class OrderPaymentAdapter implements OrderPaymentPort {
	private final OrderRepository orderRepository;
	private final ProductRepository productRepository;

	@Override
	@Transactional(readOnly = true)
	public OrderPaymentInfo getPaymentInfo(Long orderId) {
		Order order = findOrder(orderId);
		return new OrderPaymentInfo(
			order.getId(),
			order.getMemberId(),
			order.calculateTotalPrice(),
			order.getStatus().name()
		);
	}

	@Override
	public void markPaid(Long orderId) {
		Order order = findOrder(orderId);
		order.confirm();
	}

	@Override
	public void cancelByPaymentFailure(Long orderId) {
		cancelOrderAndRestoreStock(orderId);
	}

	@Override
	public void cancelByRefund(Long orderId) {
		cancelOrderAndRestoreStock(orderId);
	}

	private Order findOrder(Long orderId) {
		return orderRepository.findById(orderId)
			.orElseThrow(() -> new CustomException(ErrorCode.ORDER_NOT_FOUND));
	}

	private void cancelOrderAndRestoreStock(Long orderId) {
		Order order = findOrder(orderId);
		order.cancel();

		for (OrderItem item : order.getOrderItems()) {
			Product product = productRepository.findById(item.getProduct().getId())
				.orElseThrow(() -> new CustomException(ErrorCode.ORDER_ITEM_NOT_FOUND));
			product.restoreStock(item.getQuantity());
		}
	}
}
