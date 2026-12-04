package com.na.project.domain.product.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.product.dto.ProductCreateRequest;
import com.na.project.domain.product.dto.ProductResponse;
import com.na.project.domain.product.dto.ProductUpdateRequest;
import com.na.project.domain.product.entity.Product;
import com.na.project.domain.product.repository.ProductRepository;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

/**
 * 상품 비즈니스 로직을 처리하는 서비스입니다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

	private final ProductRepository productRepository;

	/**
	 * 신규 상품을 생성하고 저장합니다.
	 *
	 * @param request 상품 등록 요청 DTO
	 * @return 생성된 상품 응답 DTO
	 */
	@Transactional
	public ProductResponse create(ProductCreateRequest request) {
		Product product = new Product();
		product.configureProduct(
			request.name(),
			request.price(),
			request.stock(),
			request.description(),
			request.status()
		);
		Product savedProduct = productRepository.save(product);
		return toResponse(savedProduct);
	}

	/**
	 * 삭제되지 않은 전체 상품을 조회합니다.
	 *
	 * @return 상품 응답 DTO 목록
	 */
	public List<ProductResponse> findAll() {
		return productRepository.findAllByDeletedAtIsNull().stream()
			.map(this::toResponse)
			.toList();
	}

	/**
	 * 활성 상태의 상품을 ID로 조회합니다.
	 *
	 * @param id 조회할 상품 ID
	 * @return 상품 응답 DTO
	 * @throws IllegalArgumentException 존재하지 않거나 삭제된 상품인 경우
	 */
	public ProductResponse findById(Long id) {
		Product product = findActiveProduct(id);
		return toResponse(product);
	}

	/**
	 * 상품 정보를 수정합니다.
	 *
	 * @param id 수정할 상품 ID
	 * @param request 상품 수정 요청 DTO
	 * @return 수정된 상품 응답 DTO
	 * @throws IllegalArgumentException 존재하지 않거나 삭제된 상품인 경우
	 */
	@Transactional
	public ProductResponse update(Long id, ProductUpdateRequest request) {
		Product product = findActiveProduct(id);
		product.update(
			request.name(),
			request.price(),
			request.stock(),
			request.description(),
			request.status()
		);
		return toResponse(product);
	}

	/**
	 * 상품을 삭제합니다. 이미 삭제된 상품이면 그대로 종료합니다.
	 *
	 * @param id 삭제할 상품 ID
	 * @throws IllegalArgumentException 존재하지 않는 상품 ID인 경우
	 */
	@Transactional
	public void delete(Long id) {
		Product product = productRepository.findById(id)
			.orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND));
		if (product.getDeletedAt() != null) {
			return;
		}
		product.delete();
	}

	// 삭제할 상품 조회
	private Product findActiveProduct(Long id) {
		return productRepository.findByIdAndDeletedAtIsNull(id)
			.orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND));
	}

	// 엔티티 생성
	private ProductResponse toResponse(Product product) {
		return new ProductResponse(
			product.getId(),
			product.getName(),
			product.getPrice(),
			product.getStock(),
			product.getDescription(),
			product.getStatus()
		);
	}

	public Product findProductEntity(Long productId) {
		return findActiveProduct(productId);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public int deductStockOnce(Long productId, int quantity) {
		Product product = findActiveProduct(productId);
		product.deductStock(quantity);
		productRepository.flush();
		int remainingStock = product.getStock();
		return remainingStock;
	}

	@Transactional
	public int restoreStockOnce(Long productId, int quantity) {
		Product product = findActiveProduct(productId);
		product.restoreStock(quantity);
		productRepository.flush();
		int remainingStock = product.getStock();
		return remainingStock;
	}


}