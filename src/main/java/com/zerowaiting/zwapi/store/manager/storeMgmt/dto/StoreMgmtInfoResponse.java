package com.zerowaiting.zwapi.store.manager.storeMgmt.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class StoreMgmtInfoResponse extends StoreMgmtInfoDto {
    private String storeName;
    private String address;
}
