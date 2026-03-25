package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.StoreTableDto;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableAdderRequest;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableEditorRequest;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableUpdaterRequest;
import com.zerowaiting.zwapi.store.manager.utils.StoreFinder;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkManager;

@Service
@RequiredArgsConstructor
public class TableMgmtService {
    private final TableMgmtRepository tableMgmtRepository;
    private final StoreFinder storeFinder;
    private final ModelMapper modelMapper;

    public void registerTable(Long storeId, TableAdderRequest request) {
        storeFinder.checkAuthorizationByStoreId(storeId);

        StoreTable table = modelMapper.map(request, StoreTable.class);
        tableMgmtRepository.save(table);
    }

    @Transactional
    public void editTable(Long storeId, TableEditorRequest request) {
        storeFinder.checkAuthorizationByStoreId(storeId);

        Map<Long, StoreTableDto> requestMap = request.getStoreTableList().stream()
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
        StoreTable table = checkAndGetTableByTableId(tableId);
        tableMgmtRepository.delete(table);
    }

    @Transactional
    public void updateTableStatus(TableUpdaterRequest request) {
        StoreTable table = checkAndGetTableByTableId(request.getTableId());
        table.setIsActive(request.getIsActive());
    }

    private StoreTable checkAndGetTableByTableId(Long tableId) {
        checkManager();
        Store store = storeFinder.getStoreByManagerId();

        StoreTable table = tableMgmtRepository.findById(tableId)
                .orElseThrow(() -> new NotFoundException("테이블 정보가 없습니다."));

        if (!store.equals(table.getStore()))
            throw new UnauthorizedException("해당 테이블에 대한 접근 권한이 없습니다.");

        return table;
    }
}
