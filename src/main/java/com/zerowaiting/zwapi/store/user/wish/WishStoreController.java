package com.zerowaiting.zwapi.store.user.wish;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class WishStoreController {
    private final WishStoreService wishStoreService;

    //찜하기
    @PostMapping("/store/{storeId}/wish")
    @ResponseStatus(HttpStatus.CREATED)
    public void addWish(@PathVariable("storeId") Long storeId){
            wishStoreService.addWish(storeId);
    }

    //찜 해제
    @DeleteMapping("/store/wish/{wishId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeWish(
            @PathVariable("wishId") Long wishId){
        wishStoreService.removeWish(wishId);
    }

//    //찜한 가게 불러오기
//    @GetMapping("/stores/wish")
//    public ResponseEntity<List<WishAllResponse>> getWishedStores(
//            @RequestParam(name = "userId") Long userId){
//        List<WishAllResponse> responses = wishStoreService.getWishedStores(userId);
//        return ResponseEntity.ok(responses);
//    }

    // 💡 예외 처리 핸들러 (400 Bad Request)
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalStateException(IllegalStateException e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", e.getMessage()); //
        return errorResponse;
    }
}
