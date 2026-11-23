package com.zerowaiting.zwapi.global.scheduler.timeslot;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Embeddable
@EqualsAndHashCode
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TableTimeSlotId implements Serializable {

    @Column(name = "store_table_id")
    private Long storeTableId;

    @Column(name = "date_time")
    private LocalDateTime dateTime;
}