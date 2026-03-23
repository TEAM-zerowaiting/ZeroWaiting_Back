package com.zerowaiting.zwapi.reservation.manager.dto;

import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.reservation.shared.domain.ReservationStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ReservationResponse {
    private Long reservationId;
    private LocalDateTime dateTime;
    private Integer occupiedTime;
    private Integer headcount;
    private ReservationStatus status;
    private String statusReason;

    public static ReservationResponse fromEntity(Reservation reservation) {
        return ReservationResponse.builder()
                .reservationId(reservation.getId())
                .dateTime(reservation.getDateTime())
                .occupiedTime(reservation.getOccupiedTime())
                .headcount(reservation.getHeadcount())
                .status(reservation.getStatus())
                .statusReason(reservation.getStatusReason())
                .build();
    }
}
