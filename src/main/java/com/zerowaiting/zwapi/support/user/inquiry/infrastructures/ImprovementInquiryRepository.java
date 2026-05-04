package com.zerowaiting.zwapi.support.user.inquiry.infrastructures;

import com.zerowaiting.zwapi.support.user.inquiry.domain.ImprovementInquiry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImprovementInquiryRepository extends JpaRepository<ImprovementInquiry, Long> {
}
