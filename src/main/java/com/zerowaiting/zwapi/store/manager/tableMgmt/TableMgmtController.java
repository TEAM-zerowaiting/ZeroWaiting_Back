package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableDeleterRequest;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableFacilityListDto;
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
    public TableFacilityListDto getTablesInfo(@PathVariable Long storeId) {
        return tableMgmtService.getTableListInfo(storeId);
    }

    @PostMapping("/tables/register")
    @ResponseStatus(HttpStatus.OK)
    public void createTables(@RequestBody TableFacilityListDto request) {
        tableMgmtService.createTables(request);
    }

    @PutMapping("/tables/edit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editTablesInfo(@RequestBody TableFacilityListDto request) {
        tableMgmtService.editTablesInfo(request);
    }

    @DeleteMapping("/tables/deletion")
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
