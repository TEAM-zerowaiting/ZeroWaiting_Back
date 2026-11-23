package com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable;

import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlotId;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeslotDto {
    private TableTimeSlotId id;
    private LocalDateTime dateTime;
    private Long isActive;
}
