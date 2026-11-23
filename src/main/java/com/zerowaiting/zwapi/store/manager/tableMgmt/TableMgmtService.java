package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.*;
import com.zerowaiting.zwapi.store.manager.utils.StoreFinder;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreFacility;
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
    private final FacilityMgmtRepository facilityMgmtRepository;
    private final TableTimeSlotRepository timeSlotRepository;
    private final StoreFinder storeFinder;
    private final ModelMapper modelMapper;

    public TableFacilityListDto getTableListInfo(Long storeId) {
        List<StoreTable> storeTableList = tableMgmtRepository.findByStoreId(storeId);
        List<StoreTableDto> storeTableDtoList = storeTableList.stream()
                .map(table -> modelMapper.map(table, StoreTableDto.class))
                .toList();

        List<StoreFacility> storeFacilityList = facilityMgmtRepository.findByStoreId(storeId);
        List<StoreFacilityDto> storeFacilityDtoList = storeFacilityList.stream()
                .map(facility -> modelMapper.map(facility, StoreFacilityDto.class))
                .toList();

        return TableFacilityListDto.builder()
                .storeId(storeId)
                .storeTableList(storeTableDtoList)
                .storeFacilityList(storeFacilityDtoList)
                .build();
    }

    @Transactional
    public void createTables(TableFacilityListDto request) {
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

        List<StoreFacility> storeFacilityList = request.getStoreFacilityList().stream()
                .map(dto -> {
                    return StoreFacility.builder()
                            .store(store)
                            .col(dto.getCol())
                            .row(dto.getRow())
                            .tableType(dto.getType())
                            .build();
                })
                .toList();

        tableMgmtRepository.saveAll(storeTableList);
        facilityMgmtRepository.saveAll(storeFacilityList);
    }

    @Transactional
    public void editTablesInfo(TableFacilityListDto request) {
        storeFinder.checkAuthorizationByStoreId(request.getStoreId());

        List<StoreTableDto> storeTableDtoList = request.getStoreTableList().stream()
                .peek(dto -> {
                    if (dto.getTableName() == null) dto.setTableName("");
                    if (dto.getMinimumOrderAmount() == null) dto.setMinimumOrderAmount(0);
                }).toList();


        Map<Long, StoreTableDto> tableMap = storeTableDtoList.stream()
                .collect(Collectors.toMap(
                        StoreTableDto::getTableId,
                        req -> req
                ));

        List<Long> storeTableIdList = storeTableDtoList.stream()
                .map(StoreTableDto::getTableId)
                .toList();

        List<StoreTable> tableList = tableMgmtRepository.findAllById(storeTableIdList);

        for (StoreTable table : tableList) {
            StoreTableDto matchingRequest = tableMap.get(table.getId());

            if (matchingRequest != null) {
                table.updateTable(matchingRequest);
            }
        }

        Map<Long, StoreFacilityDto> facilityMap = request.getStoreFacilityList().stream()
                .collect(Collectors.toMap(
                        StoreFacilityDto::getFacilityId,
                        req -> req
                ));

        List<Long> facilityIdList = request.getStoreFacilityList().stream()
                .map(StoreFacilityDto::getFacilityId)
                .toList();

        List<StoreFacility> facilityList = facilityMgmtRepository.findAllById(facilityIdList);

        for (StoreFacility facility : facilityList) {
            StoreFacilityDto matchingRequest = facilityMap.get(facility.getId());

            if (matchingRequest != null) {
                facility.updateFacility(matchingRequest);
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
