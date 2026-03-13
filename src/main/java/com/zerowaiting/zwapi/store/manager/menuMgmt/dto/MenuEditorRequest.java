package com.zerowaiting.zwapi.store.manager.menuMgmt.dto;

import com.zerowaiting.zwapi.store.manager.menuMgmt.domain.Menu;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuEditorRequest {
    private Long id;
    private String name;
    private Long price;
    private String description;
    private String imageUrl;

    public static MenuEditorRequest toDTO(Menu menu) {
        return MenuEditorRequest.builder()
                .id(menu.getId())
                .name(menu.getName())
                .price(menu.getPrice())
                .description(menu.getDescription())
                .imageUrl(menu.getImageUrl())
                .build();
    }
}

