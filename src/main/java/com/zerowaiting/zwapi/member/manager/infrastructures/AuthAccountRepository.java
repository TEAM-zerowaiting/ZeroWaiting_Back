package com.zerowaiting.zwapi.member.manager.infrastructures;

import com.zerowaiting.zwapi.member.manager.domain.ManagerAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuthAccountRepository extends JpaRepository<ManagerAccount, Long> {
    List<ManagerAccount> findByManagerIdIn(List<Long> managerIdList);

}
