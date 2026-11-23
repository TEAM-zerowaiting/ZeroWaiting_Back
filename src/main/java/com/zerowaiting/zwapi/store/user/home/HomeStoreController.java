package com.zerowaiting.zwapi.store.user.home;

import com.zerowaiting.zwapi.store.user.home.dto.*;
import com.zerowaiting.zwapi.store.user.home.dto.eventstore.EventStoreResponseList;
import com.zerowaiting.zwapi.store.user.home.dto.newstore.NewStoreResponseList;
import com.zerowaiting.zwapi.store.user.home.dto.recentstore.RecentStoreResponse;
import com.zerowaiting.zwapi.store.user.home.dto.recentstore.RecentStoreResponseList;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class HomeStoreController {
    private final HomeStoreService homeStoreService;

    //타임어택 가게 불러오기
    @GetMapping("/time-attack")
    @ResponseStatus(HttpStatus.OK)
    public TimeAttackStoreResponse getTimeAttackStores(
            @RequestParam("longitude") Double longitude,
            @RequestParam("latitude") Double latitude){
        return homeStoreService.getTimeAttackStores(longitude, latitude);
    }

    //최근 방문 가게 불러오기
    @GetMapping("/recent")
    @ResponseStatus(HttpStatus.OK)
    public RecentStoreResponseList getRecentStores() {
        return homeStoreService.getRecentStores();
    }

    //할인/이벤트 가게 불러오기
    @GetMapping("/discount-event")
    @ResponseStatus(HttpStatus.OK)
    public EventStoreResponseList getDiscountEventStores() {
        return homeStoreService.getDiscountEventStores();
    }

    //새로 오픈한 가게 불러오기
    @GetMapping("/new")
    @ResponseStatus(HttpStatus.OK)
    public NewStoreResponseList getNewStores() {
        return homeStoreService.getNewStores();
    }

    //가격대별 가게 불러오기
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public StoreByPriceResponseList getStoreByPriceRange(
            @RequestParam(name = "minPrice") Integer minPrice,
            @RequestParam(name = "maxPrice") Integer maxPrice) {
        return homeStoreService.getStoresByPriceRange(minPrice, maxPrice);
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
