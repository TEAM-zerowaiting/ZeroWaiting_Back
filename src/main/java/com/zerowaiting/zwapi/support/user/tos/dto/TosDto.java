package com.zerowaiting.zwapi.support.user.tos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TosDto {
    private Long tosId;
    private String title;
    private String text;
    private LocalDate date;
}
