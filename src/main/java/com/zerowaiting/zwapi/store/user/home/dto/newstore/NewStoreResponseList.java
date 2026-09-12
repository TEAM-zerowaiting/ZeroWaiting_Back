package com.zerowaiting.zwapi.store.user.home.dto.newstore;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class NewStoreResponseList {
    private List<NewStoreResponse> newStore;
}
