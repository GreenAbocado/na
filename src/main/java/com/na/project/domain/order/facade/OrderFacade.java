package com.na.project.domain.order.facade;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.cart.entity.CartItem;
import com.na.project.domain.cart.service.CartItemService;
import com.na.project.domain.member.entity.Member;
import com.na.project.domain.member.service.MemberService;
import com.na.project.domain.order.dto.OrtderCheckoutResponse;
import com.na.project.domain.order.dto.OrderCheckoutRequest;
import com.na.project.domain.order.dto.OrderCheckoutResponse;
import com.na.project.domain.order.dto.OrderResponse;
import com.na.project.domain.order.entity.Order;
import com.na.project.domain.order.entity.OrderItem;
import com.na.project.domain.order.service.OrderService;
import com.na.project.domain.payment.entity.Payment;
import com.na.project.domain.payment.service.PaymentService;
import com.na.project.domain.product.entity.Product;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderFacade {
	private final CartItemService cartItemService;
	private final MemberService memberService;
	private final OrderService orderService;
	private final PaymentService paymentService;

	public OrtderCheckoutResponse getCheckout(Long memberId, List<Long> cartItemIds) {
		List<CartItem> cartItems = getValidateCartItems(
			memberId, cartItemIds != null ? cartItemIds : List.of()
		);

		List<OrtderCheckoutResponse.CheckoutItemResponse> items = cartItems.stream()
			.map(cartItem -> {
				int price = cartItem.getProduct().getPrice();
				int subtotal = price * cartItem.getQuantity();
				return new OrtderCheckoutResponse.CheckoutItemResponse(
					cartItem.getProductId(),
					cartItem.getProduct().getName(),
					price,
					cartItem.getQuantity(),
					subtotal
				);
			})
			.toList();

		int totalPrice = items.stream()
			.mapToInt(OrtderCheckoutResponse.CheckoutItemResponse::subtotal)
			.sum();

		return new OrtderCheckoutResponse(items, totalPrice);
	}

	@Transactional
	public OrderCheckoutResponse createOrder(Long memberId, OrderCheckoutRequest request) {
		List<Long> cartItemIds = (request != null) ? request.cartItemIds() : List.of();

		Member member = memberService.findById(memberId);

		List<CartItem> cartItems = getValidateCartItems(memberId, cartItemIds);

		List<OrderItem> orderItems = new ArrayList<>();

		for (CartItem cartItem : cartItems) {
			Product product = cartItem.getProduct();
			product.deductStock(cartItem.getQuantity());

			OrderItem orderItem = new OrderItem(
				product,
				product.getPrice(),
				cartItem.getQuantity()
			);
			orderItems.add(orderItem);
		}
		int totalPrice = orderItems.stream().mapToInt(OrderItem::getSubtotal).sum();

		Order order = orderService.createOrder(member, orderItems, totalPrice);

		Payment payment = paymentService.createPayment(order.getId(), order.calculateTotalPrice());

		List<Long> orderedItemIds = cartItems.stream().map(CartItem::getId).toList();
		cartItemService.clearCartItems(orderedItemIds, memberId);

		return new OrderCheckoutResponse(
			order.getId(),
			payment.getPortonePaymentId(),
			payment.getTotalAmount(),
			order.getOrderName(),
			order.getStatus().name()
		);
	}

	public List<OrderResponse> getOrders(Long memberId) {
		List<Order> orders = orderService.findOrderEntities(memberId);
		List<Long> orderIds = orders.stream().map(Order::getId).toList();
		Map<Long, String> paymentMap = paymentService.findPaymentIdMapByOrderIds(orderIds);

		return orders.stream()
			.map(order -> orderService.toResponse(order, paymentMap.get(order.getId())))
			.toList();
	}

	public OrderResponse getOrder(Long memberId, Long orderId) {
		Order order = orderService.findOrderEntity(orderId);
		if (!order.getMemberId().equals(memberId)) {
			throw new CustomException(ErrorCode.ORDER_NOT_FOUND);
		}
		String portonePaymentId = paymentService.findPaymentIdByOrderId(orderId).orElseThrow(
			() -> new CustomException(ErrorCode.PAYMENT_NOT_FOUND)
		);
		return orderService.toResponse(order, portonePaymentId);
	}

	private List<CartItem> getValidateCartItems(Long memberId, List<Long> cartItemIds) {
		List<CartItem> cartItems = cartItemIds.isEmpty()
			? cartItemService.findCartEntities(memberId)
			: cartItemService.findCartEntitiesByIds(memberId, cartItemIds);

		if (cartItems.isEmpty()) {
			throw new CustomException(ErrorCode.CART_EMPTY);
		}

		if (!cartItemIds.isEmpty() && cartItems.size() != cartItemIds.size()) {
			throw new CustomException(ErrorCode.CART_ITEM_NOT_FOUND);
		}

		return cartItems;
	}

	@Transactional
	public void cancelOrder(Long memberId, Long orderId) {
		Order order = orderService.findOrderEntity(orderId);
		if (!order.getMemberId().equals(memberId)) {
			throw new CustomException(ErrorCode.ORDER_NOT_FOUND);
		}
		order.cancel();
		for (OrderItem orderItem : order.getOrderItems()) {
			orderItem.getProduct().restoreStock(orderItem.getQuantity());
		}
	}
}

