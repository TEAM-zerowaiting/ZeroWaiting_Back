package com.zerowaiting.zwapi.member.admin.password;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminPWRepository extends JpaRepository<AdminPassword, Long> {
    Optional<AdminPassword> findByAdminId(Long id);
}
