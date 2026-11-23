package com.zerowaiting.zwapi.store.user.search;

import com.zerowaiting.zwapi.store.user.search.dto.RequirementsRequest;
import com.zerowaiting.zwapi.store.user.search.dto.RequirementsDto;
import com.zerowaiting.zwapi.store.user.search.dto.SearchStoreResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stores/search")
public class SearchStoreController {
    private final SearchStoreService searchStoreService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public SearchStoreResponse searchStore(
            @ModelAttribute RequirementsRequest request) {
        return searchStoreService.searchStores(request, 0L);
    }

}