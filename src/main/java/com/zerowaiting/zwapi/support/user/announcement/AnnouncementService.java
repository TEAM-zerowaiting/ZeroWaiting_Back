package com.zerowaiting.zwapi.support.user.announcement;

import com.zerowaiting.zwapi.support.user.announcement.dto.AnnouncementDetailResponse;
import com.zerowaiting.zwapi.support.user.announcement.dto.AnnouncementDto;
import com.zerowaiting.zwapi.support.user.announcement.dto.AnnouncementsResponse;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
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
    private final ModelMapper modelMapper;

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

    public AnnouncementDetailResponse getAnnouncementDetail(Long announcementId) {
        checkUser();

        Announcement announcement = announcementRepository.findById(announcementId)
                .orElseThrow(()-> new IllegalArgumentException("공지사항 상세보기에 실패하였습니다."));

        //Entity -> DTO
        AnnouncementDetailResponse response = modelMapper.map(announcement, AnnouncementDetailResponse.class);

        response.setAnnouncementId(announcement.getId());
        response.setDate(announcement.getCreatedAt().toLocalDate());

        return response;
    }
}
