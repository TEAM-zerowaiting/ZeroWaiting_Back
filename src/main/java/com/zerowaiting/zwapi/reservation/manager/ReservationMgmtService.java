package com.zerowaiting.zwapi.reservation.manager;

import com.zerowaiting.zwapi.reservation.manager.dto.ReservationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationMgmtService {
    private final ReservationMgmtRepository reservationMgmtRepository;

    public List<ReservationResponse> getReservationsForManager(Long storeId) {
        return reservationMgmtRepository.findAllByStore_IdOrderByCreatedAtDesc(storeId)
                .stream()
                .map(ReservationResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
