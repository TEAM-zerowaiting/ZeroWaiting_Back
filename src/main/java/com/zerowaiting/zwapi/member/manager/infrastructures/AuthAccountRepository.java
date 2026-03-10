package com.zerowaiting.zwapi.member.manager.infrastructures;

import com.zerowaiting.zwapi.member.manager.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthAccountRepository extends JpaRepository<Account, Long> {
}
