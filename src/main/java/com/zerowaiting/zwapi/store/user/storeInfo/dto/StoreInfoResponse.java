package com.zerowaiting.zwapi.store.user.storeInfo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreInfoResponse {
    private Long storeId;
    private String address;
    private String addressDetail;
    private String intro;
    private String phoneNumber;
    private String note;
    private String closeDate;
    private Boolean isActive;

    private List<OpeningTimeDto> openingTime;
    private List<PaymentMethodDto> paymentMethods;
    private List<AmenityDto> amenities;

    //결제수단을 위한 내부DTO
    //가게에서 결제수단으로 지원하는 방법들(유저의 결제내역과 다름)
    @Getter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PaymentMethodDto {
        private Long paymentMethodId;
        private String paymentMethod;
    }

    //편의시설을 위한 내부 DTO (홈 화면과 달리 ID가 필요함)
    @Getter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AmenityDto {
        private Long amenityId;
        private String amenity;
    }
}
