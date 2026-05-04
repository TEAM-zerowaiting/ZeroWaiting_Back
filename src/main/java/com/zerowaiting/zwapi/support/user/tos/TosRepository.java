package com.zerowaiting.zwapi.support.user.tos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TosRepository extends JpaRepository<Tos, Long> {
    //생성일차 내림차순 정렬 조회
    List<Tos> findALlByOrderByCreatedAtDesc();
}
