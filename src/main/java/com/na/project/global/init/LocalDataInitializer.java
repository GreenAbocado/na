package com.na.project.global.init;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.na.project.domain.admin.entity.Admin;
import com.na.project.domain.admin.entity.AdminRole;
import com.na.project.domain.admin.repository.AdminRepository;

import lombok.RequiredArgsConstructor;

// 로컬 테스트 데이터 삽입용
// 테스트 데이터 양 많아지면 도메인별로 분리
@Component
@Profile("local")
@RequiredArgsConstructor
public class LocalDataInitializer implements CommandLineRunner {

	// 회원, 관리자
	private final PasswordEncoder passwordEncoder;

	// 관리자
	private final AdminRepository adminRepository;

	@Override
	public void run(String... args) throws Exception {
		initSuperAdmin();
		initCsAdmin();
		initOperatorAdmin();
	}

	// 관리자
	private void initSuperAdmin() {
		Admin superAdmin = Admin.builder()
			.name("super")
			.email("super@email.com")
			.password(passwordEncoder.encode("password1@"))
			.phoneNumber("01000000000")
			.role(AdminRole.CS)
			.build();

		superAdmin.approve();
		superAdmin.changeRole(AdminRole.SUPER);
		adminRepository.save(superAdmin);
	}

	private void initCsAdmin() {
		Admin csAdmin = Admin.builder()
			.name("cs")
			.email("cs@email.com")
			.password(passwordEncoder.encode("password1@"))
			.phoneNumber("01011111111")
			.role(AdminRole.CS)
			.build();

		csAdmin.approve();
		adminRepository.save(csAdmin);
	}

	private void initOperatorAdmin() {
		Admin operatorAdmin = Admin.builder()
			.name("operator")
			.email("operator@email.com")
			.password(passwordEncoder.encode("password1@"))
			.phoneNumber("01022222222")
			.role(AdminRole.OPERATOR)
			.build();

		operatorAdmin.approve();
		adminRepository.save(operatorAdmin);
	}

}
