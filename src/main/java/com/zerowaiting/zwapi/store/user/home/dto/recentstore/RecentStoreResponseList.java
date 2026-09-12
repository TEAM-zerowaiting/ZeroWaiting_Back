package com.zerowaiting.zwapi.store.user.home.dto.recentstore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecentStoreResponseList {
    private List<RecentStoreResponse> recentVisitedStore;
}
