package com.zerowaiting.zwapi.store.shared.table.applications;

import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.OpeningHourMgmtRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.tableMgmt.TableMgmtRepository;
import com.zerowaiting.zwapi.store.shared.openingTime.domain.StoreOpeningHours;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import com.zerowaiting.zwapi.store.shared.table.domain.TableTimeSlot;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component // Spring 빈으로 등록해서 BatchConfig에서 주입받기 위함
@RequiredArgsConstructor
public class TimeSlotItemReader implements ItemReader<TableTimeSlot>, InitializingBean {
    private final TableMgmtRepository tableMgmtRepository;
    private final OpeningHourMgmtRepository openingHourMgmtRepository;
    private final Queue<TableTimeSlot> queue = new LinkedList<>();

    @Override
    public void afterPropertiesSet() {
        LocalDate targetDate = LocalDate.now().plusDays(30);
        DayOfWeek dayOfWeek = targetDate.getDayOfWeek();
        List<StoreTable> tables = tableMgmtRepository.findAllWithStore();
        Map<Long, StoreOpeningHours> openingHoursMap = openingHourMgmtRepository.findAllByDayOfWeek(dayOfWeek)
                .stream().collect(Collectors.toMap(
                        oh -> oh.getStore().getId(),
                        oh -> oh
                        ));

        for (StoreTable storeTable : tables) {
            Store store = storeTable.getStore();

            StoreOpeningHours openingHours = openingHoursMap.get(store.getId());

            if (openingHours != null) {
                LocalTime openTime  = openingHours.getOpenTime();
                LocalTime closeTime = openingHours.getLastOrderTime();

                LocalDateTime cursor = LocalDateTime.of(targetDate, openTime);
                LocalDateTime end    = LocalDateTime.of(targetDate, closeTime);

                while (!cursor.isAfter(end)) {
                    queue.add(TableTimeSlot.builder()
                            .storeTable(storeTable)
                            .dateTime(cursor)
                            .isActive(0L)
                            .build());
                    cursor = cursor.plusMinutes(30);
                }
            }
        }

        log.info("[TimeSlot] 생성된 슬롯 총 {}건", queue.size());
    }

    @Override
    public TableTimeSlot read() {
        return queue.poll();
    }
}
