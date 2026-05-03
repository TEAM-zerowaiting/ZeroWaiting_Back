package com.zerowaiting.zwapi.support.user.announcement;

import com.zerowaiting.zwapi.support.user.announcement.dto.AnnouncementDto;
import com.zerowaiting.zwapi.support.user.announcement.dto.AnnouncementsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnnouncementService {
    private final AnnouncementRepository announcementRepository;

    public AnnouncementsResponse getAnnouncements() {
        checkUser();

        List<Announcement> announcements = announcementRepository.findAllByOrderByCreatedAtDesc();

        //Entity->DTO 변환
        List<AnnouncementDto> dtoList = announcements.stream()
                .map(announcement -> AnnouncementDto.builder()
                        .announcementId(announcement.getId())
                        .title(announcement.getTitle())
                        .date(announcement.getCreatedAt().toLocalDate())
                        .build())
                .collect(Collectors.toList());

        return new AnnouncementsResponse(dtoList);
    }
}
