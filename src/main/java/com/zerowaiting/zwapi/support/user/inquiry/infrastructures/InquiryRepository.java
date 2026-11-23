package com.zerowaiting.zwapi.support.user.inquiry.infrastructures;

import com.zerowaiting.zwapi.support.user.inquiry.domain.PersonalInquiry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryRepository extends JpaRepository<PersonalInquiry, Long> {
}
