package com.zerowaiting.zwapi.support.user.policy.infrasturctures;

import com.zerowaiting.zwapi.support.user.policy.domain.PrivacyPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PolicyRepository extends JpaRepository<PrivacyPolicy, Long> {
    //생성일차 오름차순 정렬
    List<PrivacyPolicy> findAllByOrderByCreatedAtAsc();

}
