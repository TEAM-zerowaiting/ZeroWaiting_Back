package com.zerowaiting.zwapi.reservation.user.reserve.dto;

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
public class ReserveDetailResponse {
    private ReservationInfoDto reservation;
    private PaymentInfoDto payment;
    private List<MenuInfoDto> menu;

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
        private String dateTime;
        private Integer occupiedTime;
        private Integer headCount;
        private ReservationStatus status;
        private String statusReason;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentInfoDto {
        private Long paymentId;
        private Integer totalPaymentPrice;
        private String dateTime;
        private PaymentStatus status;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuInfoDto {
        private Long menuId;
        private String imgName;
        private String imgPath;
        private String dishCategory;
        private String classification;
        private String name;
        private Integer price;
        private Integer paymentPrice;
        private Boolean signatureDish;
        private Boolean recommendedDish;
        private Boolean timeAttack;
        private Integer discountPercent;
        private Integer timeLimit;
    }
}
