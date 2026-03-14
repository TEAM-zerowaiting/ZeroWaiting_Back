package com.zerowaiting.zwapi.member.manager.infrastructures;

import com.zerowaiting.zwapi.global.enums.ManagerStatus;
import com.zerowaiting.zwapi.member.manager.domain.Manager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AuthManagerRepository extends JpaRepository<Manager, Long> {
    Boolean existsManagerByEmail(String email);
    Boolean existsManagerByPhoneNumber(String phoneNumber);
    @Query("SELECT m.email FROM Manager m WHERE m.phoneNumber = :phoneNumber")
    Optional<String> findEmailByPhoneNumber(@Param("phoneNumber") String phoneNumber);
    Optional<Manager> findByEmail(String email);
    List<Manager> findByStatus(ManagerStatus status);
}
