package com.zerowaiting.zwapi.member.user.zeropay.domain;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUserId(Long id);

    @Query("select ua from UserAccount ua where ua.user.nickname = :nickname")
    UserAccount findByNickname(@Param("nickname") String nickname);
}