package com.na.project.domain.product.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.na.project.domain.product.dto.ProductCreateRequest;
import com.na.project.domain.product.dto.ProductResponse;
import com.na.project.domain.product.dto.ProductUpdateRequest;
import com.na.project.domain.product.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 상품 도메인의 HTTP 요청을 처리하는 컨트롤러입니다.
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
	private final ProductService productService;

	/**
	 * 신규 상품을 등록합니다.
	 *
	 * @param request 상품 등록 요청 정보
	 * @return 생성된 상품 정보와 201 Created 상태 코드
	 */
	@PostMapping("/admin")
	@PreAuthorize("hasRole('SUPER')")
	public ResponseEntity<ProductResponse> create(@RequestBody @Valid ProductCreateRequest request) {
		return ResponseEntity
			.status(HttpStatus.CREATED)
			.body(productService.create(request));
	}

	/**
	 * 삭제되지 않은 전체 상품 목록을 조회합니다.
	 *
	 * @return 상품 목록 응답
	 */
	@GetMapping
	public ResponseEntity<List<ProductResponse>> list() {
		return ResponseEntity.ok(productService.findAll());
	}

	/**
	 * 특정 상품의 상세 정보를 조회합니다.
	 *
	 * @param id 조회할 상품 ID
	 * @return 상품 상세 응답
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ProductResponse> detail(@PathVariable Long id) {
		return ResponseEntity.ok(productService.findById(id));
	}

	/**
	 * 기존 상품 정보를 수정합니다.
	 *
	 * @param id 수정할 상품 ID
	 * @param request 상품 수정 요청 정보
	 * @return 수정된 상품 응답
	 */
	@PutMapping("/admin/{id}")
	@PreAuthorize("hasRole('SUPER')")
	public ResponseEntity<ProductResponse> update(
		@PathVariable Long id,
		@RequestBody @Valid ProductUpdateRequest request
	) {
		return ResponseEntity.ok(productService.update(id, request));
	}

	/**
	 * 상품을 삭제합니다.
	 *
	 * @param id 삭제할 상품 ID
	 * @return 204 No Content 응답
	 */
	@DeleteMapping("/admin/{id}")
	@PreAuthorize("hasRole('SUPER')")
	public ResponseEntity<Void> delete(
		@PathVariable Long id
	) {
		productService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
