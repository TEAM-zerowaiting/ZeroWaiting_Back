package com.zerowaiting.zwapi.store.user.home;

import com.zerowaiting.zwapi.store.user.home.dto.EventStoreResponse;
import com.zerowaiting.zwapi.store.user.home.dto.NewStoreResponse;
import com.zerowaiting.zwapi.store.user.home.dto.RecentStoreResponse;
import com.zerowaiting.zwapi.store.user.home.dto.StoreByPriceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class HomeStoreController {
    private final HomeStoreService homeStoreService;

//    //새로 오픈한 가게 불러오기
//    @GetMapping("/new")
//    public ResponseEntity<List<NewStoreResponse>> getNewStores() {
//        List<NewStoreResponse> responses = homeStoreService.getNewStores();
//        return ResponseEntity.ok(responses);
//    }
//
//    //할인/이벤트 가게 불러오기
//    @GetMapping("/discount-event")
//    public ResponseEntity<List<EventStoreResponse>> getDiscountEventStores() {
//        List<EventStoreResponse> responses = homeStoreService.getDiscountEventStores();
//        return ResponseEntity.ok(responses);
//    }
//
//    //가격대별 가게 불러오기
//    @GetMapping
//    public ResponseEntity<List<StoreByPriceResponse>> getStoreByPriceRange(
//            @RequestParam(name = "minPrice") Integer minPrice,
//            @RequestParam(name = "maxPrice") Integer maxPrice) {
//        List<StoreByPriceResponse> responses = homeStoreService.getStoresByPriceRange(minPrice, maxPrice);
//        return ResponseEntity.ok(responses);
//    }

    //최근 방문 가게 불러오기
    @GetMapping("/recent")
    @ResponseStatus(HttpStatus.OK)
    public List<RecentStoreResponse> getRecentStores() {
        return homeStoreService.getRecentStores();
    }

    //예외 처리 핸들러 (400 Bad Request)
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalStateException(IllegalStateException e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", e.getMessage());
        return errorResponse;
    }
}
