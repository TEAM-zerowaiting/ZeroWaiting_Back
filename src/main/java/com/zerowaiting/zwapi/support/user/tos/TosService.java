package com.zerowaiting.zwapi.support.user.tos;

import com.zerowaiting.zwapi.support.user.tos.dto.TosDto;
import com.zerowaiting.zwapi.support.user.tos.dto.TosListResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TosService {
    private final TosRepository tosRepository;

    public TosListResponse getTosList() {
        checkUser();

        List<Tos> tosEntities = tosRepository.findALlByOrderByCreatedAtDesc();

        //Entity -> DTO
        List<TosDto> dtoList = tosEntities.stream()
                .map(tos -> TosDto.builder()
                        .tosId(tos.getId())
                        .title(tos.getTitle())
                        .text(tos.getText())
                        .date(tos.getCreatedAt().toLocalDate())
                        .build())
                .collect(Collectors.toList());

        //subTos세팅값 설정
        String subTosContent = "본 약관은 2026년 5월 4일부터 시행됩니다.";

        return new TosListResponse(dtoList, subTosContent);
    }
}
