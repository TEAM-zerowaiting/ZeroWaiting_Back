package com.zerowaiting.zwapi.member.manager.infrastructures;

import com.zerowaiting.zwapi.member.manager.domain.BusinessDeclaration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuthBusiDeclarRepository extends JpaRepository<BusinessDeclaration, Long> {
    Boolean existsByRegisteredAddressAndBusinessNumber(String registeredAddress, String businessNumber);
    List<BusinessDeclaration> findByManagerIdIn(List<Long> managerIdList);
    Optional<BusinessDeclaration> findByManagerId(Long managerId);
}
