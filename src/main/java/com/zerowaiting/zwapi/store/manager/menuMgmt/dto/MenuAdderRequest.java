package com.zerowaiting.zwapi.store.manager.menuMgmt.dto;

import lombok.Data;

@Data
public class MenuAdderRequest {
    private String name;
    private Long price;
    private String description;
    private String imageUrl;
}
