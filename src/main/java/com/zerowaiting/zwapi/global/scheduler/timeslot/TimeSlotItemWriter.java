package com.zerowaiting.zwapi.global.scheduler.timeslot;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TimeSlotItemWriter implements ItemWriter<TableTimeSlot> {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void write(Chunk<? extends TableTimeSlot> chunk) {
        String sql = "INSERT IGNORE INTO table_time_slot (store_table_id, date_time, is_active) VALUES " +
            chunk.getItems().stream()
            .map(slot -> String.format("(%d, '%s', 0)",
                slot.getStoreTable().getId(),
                    slot.getId().getDateTime()
            )).collect(Collectors.joining(", "));

        jdbcTemplate.execute(sql);
    }
}
