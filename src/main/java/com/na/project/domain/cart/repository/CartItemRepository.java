package com.na.project.domain.cart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.na.project.domain.cart.entity.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
	@Query("SELECT ci FROM CartItem ci JOIN FETCH ci.product WHERE ci.member.id = :memberId")
	List<CartItem> findByMemberId(@Param("memberId") Long memberId);

	Optional<CartItem> findByMember_IdAndProduct_Id(Long memberId, Long productId);

	@Modifying
	@Query("DELETE FROM CartItem ci WHERE ci.id = :id AND ci.member.id = :memberId")
	int deleteByIdAndMember_Id(@Param("id") Long id, @Param("memberId") Long memberId);
}
