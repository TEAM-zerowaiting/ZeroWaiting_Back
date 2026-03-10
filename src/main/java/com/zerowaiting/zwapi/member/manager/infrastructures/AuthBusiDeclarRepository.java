package com.zerowaiting.zwapi.member.manager.infrastructures;

import com.zerowaiting.zwapi.member.manager.domain.BusinessDeclaration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthBusiDeclarRepository extends JpaRepository<BusinessDeclaration, Long> {
    Boolean existsByRegisteredAddressAndBusinessNumber(String registeredAddress, String businessNumber);
}
