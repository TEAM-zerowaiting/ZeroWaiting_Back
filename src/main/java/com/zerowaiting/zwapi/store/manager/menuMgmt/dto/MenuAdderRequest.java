package com.zerowaiting.zwapi.store.manager.menuMgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuAdderRequest {
    private String name;
    private Long price;
    private String description;
    private String imageUrl;
}
