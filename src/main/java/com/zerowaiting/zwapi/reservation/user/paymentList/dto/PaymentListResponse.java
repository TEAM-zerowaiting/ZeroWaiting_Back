package com.zerowaiting.zwapi.reservation.user.paymentList.dto;


import com.zerowaiting.zwapi.global.enums.PaymentStatus;
import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import com.zerowaiting.zwapi.global.enums.StoreCategoryEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentListResponse {
    private List<PaymentItemDto> paymentList;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentItemDto {
        private ReservationInfoDto reservation;
        private PaymentInfoDto payment;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReservationInfoDto {
        private Long reservationId;
        private Long storeId;
        private String storeName;
        private StoreCategoryEnum storeCategory;
        private String storePhoneNumber;
        private String dateTime; // 명세서 포맷: 2026.10.10.13:15
        private ReservationStatus status;
        private String imgPath;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentInfoDto {
        private Long paymentId;
        private Integer totalPaymentPrice;
        private String dateTime; // 명세서 포맷: 2026.09.10.11:46
        private PaymentStatus status;
    }
}
