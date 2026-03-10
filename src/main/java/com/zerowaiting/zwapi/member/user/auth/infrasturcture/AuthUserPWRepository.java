package com.zerowaiting.zwapi.member.user.auth.infrasturcture;

import com.zerowaiting.zwapi.member.user.auth.domain.UserPassword;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AuthUserPWRepository extends JpaRepository<UserPassword, Long> {
    @Query("SELECT up.passwordHashed FROM UserPassword up")
    List<String> findPasswordHashedAll();
    Optional<UserPassword> findByUserId(Long id);
}
