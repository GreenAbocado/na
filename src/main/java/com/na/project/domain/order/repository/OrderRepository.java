package com.na.project.domain.order.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.na.project.domain.order.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
	/*
	* 주문 목록 조회 (최신순)
	* LEFT JOIN으로 누락되는 건이 없도록 함
	* JOIN FETCH 로 N+1 방지
	 */
	@Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.orderItems WHERE o.member.id = :memberId ORDER BY o.createdAt DESC")
	List<Order> findByMemberIdOrderByCreatedAtDesc(@Param("memberId") Long memberId);

	/*
	* 주문 단건 조회
	* DISTINCT로
	 */
	@Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.orderItems WHERE o.id = :orderId")
	Optional<Order> findByIdWithOrderItems(@Param("orderId") Long orderId);

}
