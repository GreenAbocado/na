package com.na.project.domain.admin.dto.request;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.na.project.domain.admin.entity.AdminRole;
import com.na.project.domain.admin.entity.AdminStatus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public record AdminSearchRequest(
	String keyword,

	@Min(value = 0, message = "페이지는 {value} 이상이어야 합니다.")
	Integer page,

	@Min(value = 1, message = "개수는 {value}개 이상이어야 합니다.")
	@Max(value = 30, message = "개수는 {value}개 이하여야 합니다.")
	Integer size,

	@Pattern(regexp = "createdAt|updatedAt", message = "정렬 기준은 createdAt, updatedAt만 가능합니다.")
	String sortBy,

	@Pattern(regexp = "asc|desc", message = "정렬 순서는 asc, desc만 가능합니다.")
	String sortOrder,

	AdminRole role,
	AdminStatus status
) {
	public AdminSearchRequest {
		keyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
		page = (page == null) ? 0 : page;
		size = (size == null) ? 10 : size;
		sortBy = (sortBy == null || sortBy.isBlank()) ? "createdAt" : sortBy.trim();
		sortOrder = (sortOrder == null || sortOrder.isBlank()) ? "desc" : sortOrder.trim();
	}

	public Pageable toPageable() {
		return PageRequest.of(page, size,
			sortOrder.equals("desc")
				? Sort.by(Sort.Order.desc(sortBy), Sort.Order.desc("id"))
				: Sort.by(Sort.Order.asc(sortBy), Sort.Order.asc("id"))
		);
	}
}