package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto.OHTGetterResponse;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableDeleterRequest;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableListDto;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableStatusUpdaterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/store")
public class TableMgmtController {
    private final TableMgmtService tableMgmtService;

    @GetMapping("/{storeId}/tables")
    @ResponseStatus(HttpStatus.OK)
    public TableListDto getTablesInfo(@PathVariable Long storeId) {
        return tableMgmtService.getTableListInfo(storeId);
    }

    @PostMapping("/{storeId}/tables")
    @ResponseStatus(HttpStatus.OK)
    public void createTables(@RequestBody TableListDto request) {
        tableMgmtService.createTables(request);
    }

    @PutMapping("/{storeId}/tables/edit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editTablesInfo(@RequestBody TableListDto request) {
        tableMgmtService.editTablesInfo(request);
    }

    @DeleteMapping("/{storeId}/tables/deletion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStoreTables(@RequestBody TableDeleterRequest request) {
        tableMgmtService.deleteStoreTables(request);
    }


    @PostMapping("/table")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateTableStatus(@RequestBody TableStatusUpdaterRequest request) {
        tableMgmtService.updateTableStatus(request);
    }
}
