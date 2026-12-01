package com.na.project.domain.admin.entity;

import com.na.project.global.entity.SoftDeleteBaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
 * 	마지막 SUPER 관리자는 상태/역할 변경, 탈퇴 불가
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
	@Column(nullable = false, length = 15)
	private AdminRole role;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 15)
	private AdminStatus status;

	@Builder
	private Admin(String name, String email, String password, String phoneNumber, AdminRole role) {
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
}