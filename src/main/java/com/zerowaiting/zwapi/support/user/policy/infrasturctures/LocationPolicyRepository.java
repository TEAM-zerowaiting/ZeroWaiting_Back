package com.zerowaiting.zwapi.support.user.policy.infrasturctures;

import com.zerowaiting.zwapi.support.user.policy.domain.LocationPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocationPolicyRepository extends JpaRepository<LocationPolicy, Long> {
    //생성일자 오름차순 정렬 조회
    List<LocationPolicy> findAllByOrderByCreatedAtAsc();
}
