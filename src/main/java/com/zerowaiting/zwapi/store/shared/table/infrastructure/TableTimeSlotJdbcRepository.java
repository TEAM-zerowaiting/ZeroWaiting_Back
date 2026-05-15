package com.zerowaiting.zwapi.store.shared.table.infrastructure;

import com.zerowaiting.zwapi.store.shared.table.domain.TableTimeSlot;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class TableTimeSlotJdbcRepository {
    private final JdbcTemplate jdbcTemplate;

    public void bulkInsert(List<TableTimeSlot> tableReservationList) {
        String sql = "INSERT INTO store_table_reservation () VALUES ()";

    }
}
