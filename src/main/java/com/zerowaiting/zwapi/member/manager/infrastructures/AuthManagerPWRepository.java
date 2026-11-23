package com.zerowaiting.zwapi.member.manager.infrastructures;

import com.zerowaiting.zwapi.member.manager.domain.ManagerPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AuthManagerPWRepository extends JpaRepository<ManagerPassword, Long> {
    @Query("SELECT mp.passwordHashed FROM ManagerPassword mp")
    List<String> findPasswordHashedAll();
    Optional<ManagerPassword> findByManagerId(Long id);

}
