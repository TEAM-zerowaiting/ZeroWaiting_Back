package com.zerowaiting.zwapi.store.user.call;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ManagerCallRequest {
    private Integer tableNumber;
    private Long reservationId;
}
