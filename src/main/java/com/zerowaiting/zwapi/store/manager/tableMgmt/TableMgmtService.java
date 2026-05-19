package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.global.exception.BadRequestException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.*;
import com.zerowaiting.zwapi.store.manager.utils.StoreFinder;
import com.zerowaiting.zwapi.store.shared.openingTime.StoreOpeningHoursRepository;
import com.zerowaiting.zwapi.store.shared.openingTime.domain.StoreOpeningHours;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlot;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkManager;

@Service
@RequiredArgsConstructor
public class TableMgmtService {
    private final TableMgmtRepository tableMgmtRepository;
    private final TableTimeSlotRepository timeSlotRepository;
    private final StoreOpeningHoursRepository openingHoursRepository;
    private final StoreFinder storeFinder;
    private final ModelMapper modelMapper;

    public void registerTable(Long storeId, TableAdderRequest request) {
        Store store = storeFinder.checkAuthAndGetStore(storeId);

        List<StoreOpeningHours> openingHoursList = openingHoursRepository.findByStore(store);

        if (openingHoursList.isEmpty()) {
            throw new UnauthorizedException("테이블은 영업시간 설정 후 추가 가능합니다.");
        }

        if (request.getTableName() == null) request.setTableName("");
        if (request.getMinimumOrderAmount() == null) request.setMinimumOrderAmount(0);

        StoreTable table = modelMapper.map(request, StoreTable.class);
        StoreTable savedTable = tableMgmtRepository.save(table);

        LocalDate cursor = LocalDate.now();
        LocalDate end = cursor.plusDays(30);

        while (cursor.isBefore(end)) {
            DayOfWeek dayOfWeek = cursor.getDayOfWeek();

            StoreOpeningHours openingHours = openingHoursList.stream()
                    .filter(oh -> oh.getDayOfWeek().equals(dayOfWeek))
                    .findFirst()
                    .orElse(null);

            if (openingHours != null) {
                LocalTime open = openingHours.getOpenTime();
                LocalTime startBreak = openingHours.getBreakStart();
                LocalTime endBreak = openingHours.getBreakEnd();
                LocalTime close = openingHours.getCloseTime();

                // 브레이크타임 전 구간
                LocalTime timeCursor = open;
                while (timeCursor.isBefore(startBreak)) {
                    timeSlotRepository.save(
                            TableTimeSlot.of(savedTable, LocalDateTime.of(cursor, timeCursor))
                    );
                    timeCursor = timeCursor.plusMinutes(30);
                }

                // 브레이크타임 후 구간
                timeCursor = endBreak;
                while (timeCursor.isBefore(close)) {
                    timeSlotRepository.save(
                            TableTimeSlot.of(savedTable, LocalDateTime.of(cursor, timeCursor))
                    );
                    timeCursor = timeCursor.plusMinutes(30);
                }
            }

            cursor = cursor.plusDays(1);  // 날짜 커서 증가
        }
    }

    @Transactional
    public void editTable(Long storeId, TableEditorRequest request) {
        storeFinder.checkAuthorizationByStoreId(storeId);

        List<StoreTableDto> storeTableDtoList = request.getStoreTableList().stream()
                .peek(dto -> {
                    if (dto.getTableName() == null) dto.setTableName("");
                    if (dto.getMinimumOrderAmount() == null) dto.setMinimumOrderAmount(0);
                }).toList();


        Map<Long, StoreTableDto> requestMap = storeTableDtoList.stream()
                .collect(Collectors.toMap(
                        StoreTableDto::getTableId,
                        req -> req
                ));

        List<StoreTable> tableList = tableMgmtRepository.findByStoreId(storeId);

        for (StoreTable table : tableList) {
            StoreTableDto matchingRequest = requestMap.get(table.getId());

            if (matchingRequest != null) {
                table.updateTable(matchingRequest);
            }
        }
    }

    @Transactional
    public void deleteTable(Long tableId) {
        List<TableTimeSlot> reservedTimeSlots = timeSlotRepository.findAllByStoreTableIdAndIsActive(tableId);
        if (!reservedTimeSlots.isEmpty()) {
            throw new BadRequestException("해당 테이블에 예약된 손님이 있습니다. 테이블 수정 기능을 이용해주세요.");
        }

        timeSlotRepository.deleteAllByStoreTableIdAndIsActive(tableId);
        StoreTable table = checkAndGetTableByTableId(tableId);
        tableMgmtRepository.delete(table);
    }

    @Transactional
    public void updateTableStatus(TableUpdaterRequest request) {
        List<TableTimeSlot> tableTimeSlotList = checkAndGetTableTimeSlotByTableId(request.getTableId());
        tableTimeSlotList.forEach(ttsl -> ttsl.setIsActive(request.getIsActive()));
    }

    private List<TableTimeSlot> checkAndGetTableTimeSlotByTableId(Long tableId) {
        checkManager();
        Store store = storeFinder.getStoreByManagerId();

        LocalDate targetDate = LocalDate.now();
        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime endOfDay = targetDate.atTime(23, 59, 59);

        List<TableTimeSlot> tableTimeSlotList = timeSlotRepository.findAllByStoreTableIdAndDateTime(tableId, startOfDay, endOfDay);

        if (!store.equals(tableTimeSlotList.getFirst().getStoreTable().getStore()))
            throw new UnauthorizedException("해당 테이블에 대한 접근 권한이 없습니다.");

        return tableTimeSlotList;
    }

    private StoreTable checkAndGetTableByTableId(Long tableId) {
        checkManager();
        Store store = storeFinder.getStoreByManagerId();

        StoreTable table = tableMgmtRepository.findById(tableId).orElseThrow(
                () -> new NotFoundException("존재하지 않는 테이블입니다.")
        );

        if (!store.equals(table.getStore()))
            throw new UnauthorizedException("해당 테이블에 대한 접근 권한이 없습니다.");

        return table;
    }
}
