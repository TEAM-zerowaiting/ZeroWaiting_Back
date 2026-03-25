package com.zerowaiting.zwapi.store.manager.tableMgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TableEditorRequest {
    private List<StoreTableDto> storeTableList;
}
