package com.zerowaiting.zwapi.member.user.shared.infrasturctures;

import com.zerowaiting.zwapi.member.user.shared.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Boolean existsUserByEmail(String email);
    Boolean existsUserByPhoneNumber(String phoneNumber);
    @Query("SELECT u.email FROM User u WHERE u.phoneNumber = :phoneNumber")
    Optional<String> findEmailByPhoneNumber(@Param("phoneNumber") String phoneNumber);
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    Optional<User> findByProviderAndProviderId(String provider, String ProviderId);
}
