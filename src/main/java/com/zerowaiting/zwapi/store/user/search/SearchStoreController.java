package com.zerowaiting.zwapi.store.user.search;

import com.zerowaiting.zwapi.store.user.search.dto.RequirementsRequest;
import com.zerowaiting.zwapi.store.user.search.dto.RequirementsResponse;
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
    public List<RequirementsResponse> searchStore(
            @RequestBody RequirementsRequest request) {

        return searchStoreService.searchStores(request, 0L);
    }

    @GetMapping(params = "prev")
    @ResponseStatus(HttpStatus.OK)
    public List<RequirementsResponse> searchStore(
            @RequestParam("prev") Long prev,
            @RequestBody RequirementsRequest request){

        return searchStoreService.searchStores(request, prev);
    }

}
