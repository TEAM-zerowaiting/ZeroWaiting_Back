package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.*;
import com.zerowaiting.zwapi.store.manager.utils.StoreFinder;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import com.zerowaiting.zwapi.store.shared.table.domain.TableTimeSlot;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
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

    public void registerTable(Long storeId, TableAdderRequest request) {
        storeFinder.checkAuthorizationByStoreId(storeId);

        if (request.getTableName() == null) request.setTableName("");
        if (request.getMinimumOrderAmount() == null) request.setMinimumOrderAmount(0);

        StoreTable table = modelMapper.map(request, StoreTable.class);
        tableMgmtRepository.save(table);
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
