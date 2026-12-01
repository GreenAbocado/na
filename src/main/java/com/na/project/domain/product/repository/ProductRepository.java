package com.na.project.domain.product.repository;

import java.util.List;
import java.util.Optional;

import com.na.project.domain.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 상품 엔티티의 데이터 접근을 담당하는 리포지토리입니다.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findAllByDeletedAtIsNull();

	Optional<Product> findByIdAndDeletedAtIsNull(Long id);
}