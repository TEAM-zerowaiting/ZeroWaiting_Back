package com.zerowaiting.zwapi.global.scheduler.timeslot;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.shared.openingTime.StoreOpeningHoursRepository;
import com.zerowaiting.zwapi.store.shared.openingTime.domain.StoreOpeningHours;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.StoreTableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.annotation.BeforeStep;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@StepScope
@RequiredArgsConstructor
public class TimeSlotItemReader implements ItemReader<TableTimeSlot> {

    private final StoreRepository storeRepository;
    private final StoreOpeningHoursRepository openingHoursRepository;
    private final StoreTableRepository tableRepository;

    private List<Store> storeList;
    private int storeIndex = 0;
    private final Queue<TableTimeSlot> slotBuffer = new LinkedList<>();

    // Job 파라미터에서 받은 날짜 (없으면 오늘 + 30일 기본값)
    private LocalDate targetDate;

    @BeforeStep
    public void beforeStep(StepExecution stepExecution) {
        this.storeList = storeRepository.findAll();
        this.storeIndex = 0;
        this.slotBuffer.clear();

        // Job 파라미터에서 targetDate 꺼내기, 없으면 기본값
        LocalDate paramDate = stepExecution.getJobParameters().getLocalDate("targetDate");
        this.targetDate = (paramDate != null) ? paramDate : LocalDate.now().plusDays(30);

        log.info("[TimeSlotReader] targetDate: {}", this.targetDate);

        int expected = 0;
        for (Store store : storeList) {
            DayOfWeek dayOfWeek = targetDate.getDayOfWeek();
            StoreOpeningHours openingHours = openingHoursRepository
                    .findByStoreAndDayOfWeek(store, dayOfWeek);

            if (openingHours == null) continue;

            List<StoreTable> tables = tableRepository.findByStore(store);

            int morningSlots   = countSlots(openingHours.getOpenTime(), openingHours.getBreakStart());
            int afternoonSlots = countSlots(openingHours.getBreakEnd(), openingHours.getCloseTime());

            expected += (morningSlots + afternoonSlots) * tables.size(); // 전체 가게 루프 돌면서 expected 슬롯 수 계산함.
        }

        stepExecution.getJobExecution()
                .getExecutionContext()
                .putInt("expectedCount", expected); // JobExecutionContext에 expectedCount를 저장함. 나중에 다 생성하고 실제로 valid하게 생성되었는지 확인하기 위함.

    }
    // 10, 15 -> 10 10.5 11 11.5 12 12.5 13 13.5 14 14.5 => 10개  27개 생성
    // 15. 23.5 -> 15 15.5 16 16.5 17 17.5 18 18.5 19 19.5 20 20.5 21 21.5 22 22.5 23 => 17 개
    private int countSlots(LocalTime start, LocalTime end) {
        int count = 0;
        LocalTime cursor = start;
        while (cursor.isBefore(end)) {
            count++;
            cursor = cursor.plusMinutes(30);
        }
        return count;
    }

    @Override
    public synchronized TableTimeSlot read() throws Exception {
        while (slotBuffer.isEmpty()) {
            if (storeIndex >= storeList.size()) return null;
            Store store = storeList.get(storeIndex++);
            generateSlots(store).forEach(slotBuffer::offer);
        }
        return slotBuffer.poll();
    }

    private List<TableTimeSlot> generateSlots(Store store) {
        List<TableTimeSlot> slotList = new ArrayList<>();
        DayOfWeek dayOfWeek = targetDate.getDayOfWeek();

        StoreOpeningHours openingHours = openingHoursRepository
                .findByStoreAndDayOfWeek(store, dayOfWeek);

        if (openingHours == null) return slotList;

        List<StoreTable> storeTableList = tableRepository.findByStore(store);

        // 브레이크타임 전 구간
        LocalTime cursor = openingHours.getOpenTime();
        while (cursor.isBefore(openingHours.getBreakStart())) {
            for (StoreTable table : storeTableList) {
                slotList.add(TableTimeSlot.of(table, LocalDateTime.of(targetDate, cursor)));
            }
            cursor = cursor.plusMinutes(30);
        }

        // 브레이크타임 후 구간 (break_start == break_end 이면 브레이크 없음 → 전구간 연속)
        cursor = openingHours.getBreakEnd();
        while (cursor.isBefore(openingHours.getCloseTime())) {
            for (StoreTable table : storeTableList) {
                slotList.add(TableTimeSlot.of(table, LocalDateTime.of(targetDate, cursor)));
            }
            cursor = cursor.plusMinutes(30);
        }

        return slotList;
    }
}