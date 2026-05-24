package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.*;
import com.zerowaiting.zwapi.store.manager.utils.StoreFinder;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlot;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkManager;

@Service
@RequiredArgsConstructor
public class TableMgmtService {
    private final TableMgmtRepository tableMgmtRepository;
    private final TableTimeSlotRepository timeSlotRepository;
    private final StoreFinder storeFinder;
    private final ModelMapper modelMapper;

    public TableListDto getTableListInfo(Long storeId) {
        storeFinder.checkAuthorizationByStoreId(storeId);

        List<StoreTable> storeTableList = tableMgmtRepository.findByStoreId(storeId);


        if (storeTableList == null) {
            return TableListDto.builder()
                    .storeId(storeId)
                    .storeTableList(Collections.emptyList())
                    .build();
        }

        List<StoreTableDto> storeTableDtoList = storeTableList.stream()
                .map(table -> modelMapper.map(table, StoreTableDto.class))
                .toList();

        return TableListDto.builder().storeId(storeId).storeTableList(storeTableDtoList).build();
    }

    @Transactional
    public void createTables(TableListDto request) {
        Store store = storeFinder.checkAuthAndGetStore(request.getStoreId());

        List<StoreTableDto> storeTableDtoList = request.getStoreTableList().stream()
                .peek(dto -> {
                    if (dto.getTableName() == null) dto.setTableName("");
                    if (dto.getMinimumOrderAmount() == null) dto.setMinimumOrderAmount(0);
                }).toList();

        List<StoreTable> storeTableList = storeTableDtoList.stream()
                .map(dto -> {
                    return StoreTable.builder()
                            .store(store)
                            .tableNumber(dto.getTableNumber())
                            .tableName(dto.getTableName())
                            .col(dto.getCol())
                            .row(dto.getRow())
                            .tableCapacity(dto.getTableCapacity())
                            .minimumOrderAmount(dto.getMinimumOrderAmount())
                            .isActive(dto.getIsActive())
                            .tableType(dto.getType())
                            .build();
                })
                .toList();

        tableMgmtRepository.saveAll(storeTableList);
    }

    @Transactional
    public void editTablesInfo(TableListDto request) {
        storeFinder.checkAuthorizationByStoreId(request.getStoreId());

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

        List<Long> storeTableIdList = storeTableDtoList.stream()
                .map(StoreTableDto::getTableId)
                .toList();

        List<StoreTable> tableList = tableMgmtRepository.findAllById(storeTableIdList);

        for (StoreTable table : tableList) {
            StoreTableDto matchingRequest = requestMap.get(table.getId());

            if (matchingRequest != null) {
                table.updateTable(matchingRequest);
            }
        }
    }

    public void deleteStoreTables(TableDeleterRequest request) {
        storeFinder.checkAuthorizationByStoreId(request.getStoreId());

        tableMgmtRepository.deleteAllById(request.getStoreTableIdList());
    }

    @Transactional
    public void updateTableStatus(TableStatusUpdaterRequest request) {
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
}
