package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto.StoreOpeningHourDto;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableAdderRequest;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableEditorRequest;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableUpdaterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/store")
public class TableMgmtController {
    private final TableMgmtService tableMgmtService;

    @PostMapping("/{storeId}/table")
    @ResponseStatus(HttpStatus.CREATED)
    public void registerTable(@PathVariable Long storeId, @RequestBody TableAdderRequest request) {
        tableMgmtService.registerTable(storeId, request);
    }

    @PutMapping("/{storeId}/table-edit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editTable(@PathVariable Long storeId, @RequestBody TableEditorRequest request) {
        tableMgmtService.editTable(storeId, request);
    }

    @DeleteMapping("/table/{tableId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTable(@PathVariable Long tableId) {
        tableMgmtService.deleteTable(tableId);
    }

    @PostMapping("/table")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateTableStatus(@RequestBody TableUpdaterRequest request) {
        tableMgmtService.updateTableStatus(request);
    }

    // 예약 가능 테이블 시간대 추가 30일치 있는거 그거 말하는거


    // 예약 없음 & 날짜 지난 테이블 시간대 삭제
}
