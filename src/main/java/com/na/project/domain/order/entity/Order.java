package com.na.project.domain.order.entity;

import java.util.ArrayList;
import java.util.List;

import com.na.project.domain.member.entity.Member;
import com.na.project.global.entity.SoftDeleteBaseEntity;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends SoftDeleteBaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "member_id", nullable = false)
	private Member member;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
	private OrderStatus status = OrderStatus.PENDING_PAYMENT;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OrderItem> orderItems = new ArrayList<>();

	public Order(Member member, List<OrderItem> orderItems) {
		this.member = member;
		if (orderItems != null) {
			orderItems.forEach(this::addOrderItem);
		}
	}

	public Long getMemberId() {
		return member.getId();
	}

	public void addOrderItem(OrderItem orderItem) {
		this.orderItems.add(orderItem);
		orderItem.setOrder(this);
	}

	public int calculateTotalPrice() {
		return orderItems.stream()
			.mapToInt(item -> item.getOrderPrice() * item.getQuantity())
			.sum();
	}

	public void confirm() {
		changeStatus(OrderStatus.CONFIRMED);
	}

	public void cancel() {
		changeStatus(OrderStatus.CANCELLED);
	}

	private void changeStatus(OrderStatus targetStatus) {
		if (!this.status.canTransitTo(targetStatus)) {
			throw new CustomException(ErrorCode.INVALID_ORDER_STATUS);
		}
		this.status = targetStatus;
	}

	public String getOrderName() {
		if (orderItems.isEmpty()) {
			return "주문";
		}
		String firstName = orderItems.get(0).getProductName();
		if (orderItems.size() == 1) {
			return firstName;
		}
		return firstName + " 외 " + (orderItems.size() - 1) + "건";
	}




}
