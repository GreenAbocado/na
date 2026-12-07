package com.na.project.domain.member.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.na.project.domain.member.entity.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {
	boolean existsByEmail(String email);

	boolean existsByPhoneNumber(String phoneNumber);

	Optional<Member> findByIdAndDeletedAtIsNull(Long id);

	Optional<Member> findByEmailAndDeletedAtIsNull(String email);

	Page<Member> findAllByDeletedAtIsNull(Pageable pageable);
}