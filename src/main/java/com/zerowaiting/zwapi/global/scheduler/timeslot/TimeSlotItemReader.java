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
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Component // Spring 빈으로 등록해서 BatchConfig에서 주입받기 위함
@RequiredArgsConstructor
public class TimeSlotItemReader implements ItemReader<TableTimeSlot> {

    private final StoreRepository storeRepository;
    private final StoreOpeningHoursRepository openingHoursRepository;
    private final StoreTableRepository tableRepository;

    private List<Store> storeList;
    private int storeIndex = 0;
    private final Queue<TableTimeSlot> slotBuffer = new LinkedList<>();

    @BeforeStep // step 실행 전에 딱 한번만 실행 됨.
    public void beforeStep(StepExecution stepExecution) {
        this.storeList = storeRepository.findAll();

        LocalDate target = LocalDate.now().plusDays(30);

        int expected = 0;
        for (Store store : storeList) {
            DayOfWeek dayOfWeek = target.getDayOfWeek();
            StoreOpeningHours openingHours = openingHoursRepository
                    .findByStoreAndDayOfWeek(store, dayOfWeek);

            if (openingHours == null) continue;

            List<StoreTable> tables = tableRepository.findByStore(store);

            // 브레이크타임 전 슬롯 수
            int morningSlots = countSlots(openingHours.getOpenTime(), openingHours.getBreakStart());
            // 브레이크타임 후 슬롯 수
            int afternoonSlots = countSlots(openingHours.getBreakEnd(), openingHours.getCloseTime());

            expected += (morningSlots + afternoonSlots) * tables.size();
        }

        // validateStep에서 꺼낼 수 있도록 JobExecutionContext에 저장
        stepExecution.getJobExecution()
                .getExecutionContext()
                .putInt("expectedCount", expected);
    }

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
            generateSlots(store).forEach(slotBuffer::offer); // 한 번 실행되면, 그 날의 opening time에 맞춰 slot이 생성된다.
        }
        return slotBuffer.poll();
    }


    // 설날 당일 휴무 뭐 이런 문구는 써놔야 하는데, 이걸 제외하고 생성은 X
    // 가게 측의 정기 휴무 같은 것을 잘 보고 예약하라고 문구를 적어야 함.
    private List<TableTimeSlot> generateSlots(Store store) {
        List<TableTimeSlot> slotList = new ArrayList<>();
        LocalDate target = LocalDate.now().plusDays(30);
        DayOfWeek dayOfWeek = target.getDayOfWeek();

        StoreOpeningHours openingHours = openingHoursRepository
                .findByStoreAndDayOfWeek(store, dayOfWeek);
        List<StoreTable> storeTableList = tableRepository.findByStore(store);

        // 브레이크타임 전 구간
        LocalTime cursor = openingHours.getOpenTime();
        while (cursor.isBefore(openingHours.getBreakStart())) {
            for (StoreTable table : storeTableList) {
                slotList.add(TableTimeSlot.of(
                        table,
                        LocalDateTime.of(target, cursor)  // date + time 합쳐서 넘김
                ));
            }
            cursor = cursor.plusMinutes(30);  // 커서 증가
        }

        // 브레이크타임 후 구간
        cursor = openingHours.getBreakEnd();
        while (cursor.isBefore(openingHours.getCloseTime())) {
            for (StoreTable table : storeTableList) {
                slotList.add(TableTimeSlot.of(
                        table,
                        LocalDateTime.of(target, cursor)
                ));
            }
            cursor = cursor.plusMinutes(30);
        }

        return slotList;
    }
}
