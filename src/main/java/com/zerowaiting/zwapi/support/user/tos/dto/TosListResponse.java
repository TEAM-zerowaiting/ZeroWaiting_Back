package com.zerowaiting.zwapi.support.user.tos.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class TosListResponse {
    private List<TosDto> tosList;
    private String subTos;
}
