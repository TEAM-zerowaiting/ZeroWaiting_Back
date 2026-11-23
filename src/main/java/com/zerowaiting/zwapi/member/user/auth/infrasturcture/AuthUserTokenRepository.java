package com.zerowaiting.zwapi.member.user.auth.infrasturcture;

import com.zerowaiting.zwapi.member.user.auth.domain.UserToken;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthUserTokenRepository extends JpaRepository<UserToken, Long> {

    Optional<UserToken> findByUser(User user);
    Optional<UserToken> findByProviderAndProviderId(String provider, String ProviderId);

}
