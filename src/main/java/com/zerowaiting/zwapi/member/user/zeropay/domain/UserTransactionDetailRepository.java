package com.zerowaiting.zwapi.member.user.zeropay.domain;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface UserTransactionDetailRepository extends JpaRepository<UserTransactionDetail, Long> {
    List<UserTransactionDetail> findByUserAccount(UserAccount account);

    List<UserTransactionDetail> findByDate(LocalDate date);

    @Query("select ut from UserTransactionDetail ut where ut.date >= :start and ut.date <= :end")
    List<UserTransactionDetail> findByTerm(@Param("start") LocalDate start, @Param("end") LocalDate end);
}