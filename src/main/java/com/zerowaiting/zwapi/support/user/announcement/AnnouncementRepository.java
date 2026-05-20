package com.zerowaiting.zwapi.support.user.announcement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    //최신 공지사항부터 내림차순으로 모두 조회
    List<Announcement> findAllByOrderByCreatedAtDesc();
}
