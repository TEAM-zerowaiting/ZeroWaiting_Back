package com.zerowaiting.zwapi.member.manager.infrastructures;

import com.zerowaiting.zwapi.member.manager.domain.Account;
import com.zerowaiting.zwapi.member.manager.domain.BusinessDeclaration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuthAccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByManagerIdIn(List<Long> managerIdList);

}
