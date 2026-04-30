package com.zerowaiting.zwapi.member.user.agreement;

import com.zerowaiting.zwapi.member.user.shared.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserLocationAgreementRepository extends JpaRepository<UserLocationAgreement, Long> {
    Optional<UserLocationAgreement> findByUser(User user);
}
