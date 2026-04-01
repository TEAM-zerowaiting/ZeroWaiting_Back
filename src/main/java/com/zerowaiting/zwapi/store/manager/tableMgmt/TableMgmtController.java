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
    public void registerTable(@RequestParam Long storeId, @RequestBody TableAdderRequest request) {
        tableMgmtService.registerTable(storeId, request);
    }

    @PostMapping("/{storeId}/table")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editTable(@RequestParam Long storeId, @RequestBody TableEditorRequest request) {
        tableMgmtService.editTable(storeId, request);
    }

    @DeleteMapping("/table/{tableId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTable(@RequestParam Long tableId) {
        tableMgmtService.deleteTable(tableId);
    }

    @PostMapping("/table")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateTableStatus(@RequestBody TableUpdaterRequest request) {
        tableMgmtService.updateTableStatus(request);
    }
}
