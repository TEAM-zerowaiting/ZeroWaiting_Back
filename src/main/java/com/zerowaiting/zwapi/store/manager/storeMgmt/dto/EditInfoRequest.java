package com.zerowaiting.zwapi.store.manager.storeMgmt.dto;

import com.zerowaiting.zwapi.store.user.dto.ThumbnailsDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EditInfoRequest {
    @NotNull(message = "가게 정보를 입력해주세요.")
    private StoreMgmtInfoDto storeMgmtInfoDto;
    @NotEmpty(message = "결제 수단을 최소 하나 이상 입력해주세요.")
    private List<StorePaymentMethodDto> paymentMethods;
    private List<StoreAmenityDto> amenities;
    private List<StoreDiscountEventDto> discountEvents;
    private List<StoreThumbnailDto> thumbnails;
}
