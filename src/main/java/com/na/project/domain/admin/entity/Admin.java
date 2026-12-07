package com.na.project.domain.admin.entity;

import com.na.project.global.entity.SoftDeleteBaseEntity;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


/*
 * 	관리자 비즈니스 규칙
 *	SUPER: 전체 권한
 * 	CS: 고객 응대 관련
 * 	OPERATOR: 전반적인 서비스 운영
 *
 *	SUPER는 전체/단건 관리자 조회, 상태/역할 변경, 가입 승인/거부 가능
 *	SUPER 간에 상태/역할 변경 불가
 * 	SUPER 관리자는 가입 불가 (역할 변경으로만 가능)
 * 	마지막 SUPER 관리자는 상태/역할 변경, 탈퇴 불가
 *  SUPER 관리자는 활성 또는 삭제로만 존재 가능
 *
 * 	탈퇴 시 개인정보 보호 및 재가입을 위해 email, phone_number, password 필드를 d_{id}로 변경
 * */

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Table(name = "admins")
public class Admin extends SoftDeleteBaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 20)
	private String name;

	@Column(nullable = false, length = 50, unique = true)
	private String email;

	@Column(nullable = false)
	private String password;

	@Column(nullable = false, length = 20, unique = true)
	private String phoneNumber;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
	private AdminRole role;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
	private AdminStatus status;

	/** 낙관적 락 버전 관리, 충돌 시 ObjectOptimisticLockingFailureException 발생 가능 (희박) */
	@Version
	private Long version;

	@Builder
	private Admin(String name, String email, String password, String phoneNumber, AdminRole role) {
		if (role == AdminRole.SUPER) {
			throw new CustomException(ErrorCode.INVALID_SIGNUP_ROLE);
		}
		this.name = name;
		this.email = email;
		this.password = password;
		this.phoneNumber = phoneNumber;
		this.role = role;
		this.status = AdminStatus.PENDING;
	}

	public boolean isActive() {
		return status == AdminStatus.ACTIVE;
	}

	public void updateProfile(String name, String phoneNumber) {
		this.name = name;
		this.phoneNumber = phoneNumber;
	}

	public void changePassword(String password) {
		this.password = password;
	}

	public boolean isSuper() {
		return this.role == AdminRole.SUPER;
	}

	@Override
	public void delete() {
		super.delete();

		String deleted = "d_" + this.id;
		this.email = deleted;
		this.phoneNumber = deleted;
		this.password = deleted;
	}

	// SUPER 관리자 제외 역할 변경 가능 (관리자 상태와 상관없이 변경 가능)
	public void changeRole(AdminRole newRole) {
		if (this.isSuper()) {
			throw new CustomException(ErrorCode.SUPER_CHANGE_REJECTED);
		}

		// 활성 상태가 아닌 SUPER 관리자가 존재할 경우 비즈니스 규칙 위반
		if (newRole == AdminRole.SUPER && !isActive()) {
			throw new CustomException(ErrorCode.ADMIN_NOT_ACTIVE);
		}

		this.role = newRole;
	}

	// SUPER 관리자 제외 상태 변경 가능
	public void changeStatus(AdminStatus newStatus) {
		if (this.isSuper()) {
			throw new CustomException(ErrorCode.SUPER_CHANGE_REJECTED);
		}

		if (!status.canTransitTo(newStatus)) {
			throw new CustomException(ErrorCode.ADMIN_STATUS_CHANGE_REJECTED);
		}
		this.status = newStatus;
	}

	public void approve() {
		if (status != AdminStatus.PENDING) {
			throw new CustomException(ErrorCode.ADMIN_STATUS_CHANGE_REJECTED);
		}

		this.status = AdminStatus.ACTIVE;
	}

	public void reject() {
		if (status != AdminStatus.PENDING) {
			throw new CustomException(ErrorCode.ADMIN_STATUS_CHANGE_REJECTED);
		}

		this.status = AdminStatus.REJECTED;
	}
}